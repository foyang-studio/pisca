package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.entity.AppetiteEventEntity
import tech.foyang.pisca.core.data.entity.ClosureEventEntity
import tech.foyang.pisca.core.data.entity.CountEventEntity
import tech.foyang.pisca.core.data.entity.DeathEventEntity
import tech.foyang.pisca.core.data.entity.EventMeta
import tech.foyang.pisca.core.data.entity.MealEventEntity
import tech.foyang.pisca.core.data.entity.OpeningCostEventEntity
import tech.foyang.pisca.core.data.entity.SaleEventEntity
import tech.foyang.pisca.core.data.entity.StockDeclarationEventEntity
import tech.foyang.pisca.core.data.entity.WeighingEventEntity
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import kotlin.time.Instant

private const val EVENT_PAYLOAD_VERSION = 1

/** Quand, d'où, et ce que l'événement annule. */
internal data class EventOrigin(
    val at: Instant,
    val source: RecordSource,
    val reversesId: String? = null,
)

/** L'événement, ses totaux et sa ligne d'outbox, dans la transaction de l'appelant. */
internal suspend fun WriteScope.insertEvent(
    batch: Batch,
    entry: HusbandryEntry,
    origin: EventOrigin,
): HusbandryEvent {
    val meta = eventMeta(batch.farmId, origin)
    val row = EventRow(PiscaId.at(now).value, entry, meta)
    insertRow(batch, row)
    addToTotals(batch, entry, sign = if (origin.reversesId == null) 1 else -1)
    eventOutbox(batch.farmId, entry.kind.code, row.id, meta) {
        put("batchId", batch.id.value)
        put(entry)
    }
    return row.toEvent(reversed = false)
}

internal suspend fun WriteScope.eventMeta(
    farmId: FarmId,
    origin: EventOrigin,
): EventMeta {
    val stamp = stamp(origin.source)
    return EventMeta(
        occurredAt = origin.at.toEpochMilliseconds(),
        zoneId = zoneOf(farmId),
        recordedAt = stamp.recordedAt,
        seq = stamp.seq,
        deviceId = stamp.deviceId,
        source = stamp.source.code,
        importBatchId = null,
        reversesId = origin.reversesId,
    )
}

internal suspend fun WriteScope.eventOutbox(
    farmId: FarmId,
    table: String,
    id: String,
    meta: EventMeta,
    values: JsonObjectBuilder.() -> Unit,
) {
    val payload: JsonObject =
        buildJsonObject {
            put("v", EVENT_PAYLOAD_VERSION)
            put("farmId", farmId.value)
            put("occurredAt", meta.occurredAt)
            put("zoneId", meta.zoneId)
            put("source", meta.source)
            put("reversesId", meta.reversesId)
            put("seq", meta.seq)
            values()
        }
    outbox(OutboxScope.Farm(farmId), table, id, OutboxKind.InsertEvent, payload)
}

private suspend fun WriteScope.insertRow(
    batch: Batch,
    row: EventRow,
) {
    val farmId = batch.farmId.value
    val batchId = batch.id.value
    val (id, entry, meta) = row
    when (entry) {
        is HusbandryEntry.Meal -> {
            husbandryWrites.insert(entry.toEntity(batch, id, meta))
        }

        is HusbandryEntry.Appetite -> {
            husbandryWrites.insert(AppetiteEventEntity(id, farmId, batchId, entry.mealId.value, entry.appetite.code, meta))
        }

        is HusbandryEntry.Deaths -> {
            husbandryWrites.insert(DeathEventEntity(id, farmId, batchId, entry.count, entry.causeId, meta))
        }

        is HusbandryEntry.Sale -> {
            val total = entry.total
            husbandryWrites.insert(
                SaleEventEntity(
                    id,
                    farmId,
                    batchId,
                    entry.count,
                    entry.weightG,
                    total?.minor,
                    total?.currency?.code,
                    meta,
                    entry.countEstimated,
                ),
            )
        }

        is HusbandryEntry.Weighing -> {
            husbandryWrites.insert(entry.sample.toEntity(batch, id, meta))
        }

        is HusbandryEntry.Count -> {
            husbandryWrites.insert(CountEventEntity(id, farmId, batchId, entry.count, entry.partial, meta))
        }

        is HusbandryEntry.StockDeclared -> {
            husbandryWrites.insert(StockDeclarationEventEntity(id, farmId, batchId, entry.range?.first, entry.range?.last, meta))
        }

        is HusbandryEntry.OpeningCosts -> {
            val currency = entry.bagPrice.currency.code
            husbandryWrites.insert(
                OpeningCostEventEntity(
                    id,
                    farmId,
                    batchId,
                    entry.feedBags,
                    entry.bagPrice.minor,
                    entry.otherSpending.minor,
                    currency,
                    meta,
                ),
            )
        }

        is HusbandryEntry.Closure -> {
            husbandryWrites.insert(ClosureEventEntity(id, farmId, batchId, entry.remainder?.code, meta))
        }
    }
}

private fun HusbandryEntry.Meal.toEntity(
    batch: Batch,
    id: String,
    meta: EventMeta,
): MealEventEntity {
    val units = meal.quantity as? FeedQuantity.Units
    return MealEventEntity(
        id = id,
        farmId = batch.farmId.value,
        batchId = batch.id.value,
        plannedDate = meal.date.toString(),
        plannedTime = meal.time.toString(),
        rank = meal.slot.rank,
        mealsOfDay = meal.slot.of,
        grams = (meal.quantity as? FeedQuantity.Grams)?.grams,
        halfUnits = units?.halfUnits,
        unitId = units?.unitId,
        mode = meal.mode.packId,
        pace = meal.pace.code,
        feedId = feedId,
        referenceG = reference?.grams,
        packVersion = reference?.packVersion,
        meta = meta,
    )
}

private fun WeighingSample.toEntity(
    batch: Batch,
    id: String,
    meta: EventMeta,
): WeighingEventEntity {
    val together = this as? WeighingSample.Together
    return WeighingEventEntity(
        id = id,
        farmId = batch.farmId.value,
        batchId = batch.id.value,
        count = together?.count,
        totalG = together?.totalG,
        gramsEach = (this as? WeighingSample.OneByOne)?.gramsEach?.joinToString(GRAMS_SEPARATOR),
        estimatedMeanG = (this as? WeighingSample.Estimated)?.meanG,
        meta = meta,
    )
}
