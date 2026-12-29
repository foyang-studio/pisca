package tech.foyang.pisca.core.data.repository

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.BatchEntity
import tech.foyang.pisca.core.data.write.ENTITY_PAYLOAD_VERSION
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.data.write.upsertOutbox
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.BatchRemainder
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.BatchTotals
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.husbandry.Takeover
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.TankId
import kotlin.time.Instant

public class RoomBatchRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : BatchRepository {
    override suspend fun start(
        farmId: FarmId,
        draft: BatchDraft,
    ): Batch = writer.write { insertBatch(farmId, draft, RecordSource.Entry) }

    override suspend fun takeOver(
        farmId: FarmId,
        takeover: Takeover,
    ): Batch =
        writer.write {
            takeover.impossible()?.let { refuse(HusbandryRefusal.ImpossibleTakeover(it)) }
            val batch = insertBatch(farmId, takeover.batch, RecordSource.Takeover)
            // Les totaux disent ce qui s'est passé avant la reprise : ils se placent juste avant elle. Corrigés plus tard à
            // la même heure, ils restent avant l'effectif déclaré ce jour-là, qui fait foi.
            val start = takeover.batch.stockedOn.atStartOfDayIn(TimeZone.of(zoneOf(farmId)))
            val before = EventOrigin(maxOf(start, Instant.fromEpochMilliseconds(now.toEpochMilliseconds() - 1)), RecordSource.Takeover)
            takeover.totals().forEach { insertEvent(batch, it, before) }
            takeover.today().forEach { insertEvent(batch, it, before.copy(at = now)) }
            batch
        }

    override suspend fun close(
        farmId: FarmId,
        batchId: BatchId,
        remainder: BatchRemainder?,
    ): Batch =
        writer.write {
            val batch = openBatch(farmId, batchId)
            val closure = insertEvent(batch, HusbandryEntry.Closure(remainder), EventOrigin(now, RecordSource.Entry))
            batch.copy(closedOn = closure.date)
        }

    override suspend fun reopen(
        farmId: FarmId,
        batchId: BatchId,
    ): Batch =
        writer.write {
            val batch = anyBatch(farmId, batchId)
            val closure =
                db
                    .husbandryDao()
                    .events(farmId.value, batchId.value, setOf(EntryKind.Closure))
                    .find { !it.reversed } ?: refuse(HusbandryRefusal.BatchNotClosed)
            if (occupied(farmId, batch.details.tankId.value)) refuse(HusbandryRefusal.TankOccupied)
            activeTank(farmId, batch.details.tankId.value)
            insertEvent(batch, closure.entry, EventOrigin(now, RecordSource.Entry, reversesId = closure.id.value))
            batch.copy(closedOn = null)
        }

    override suspend fun batch(
        farmId: FarmId,
        batchId: BatchId,
    ): Batch? = db.batchesOf(farmId).find { it.id == batchId }

    override suspend fun batches(farmId: FarmId): List<Batch> = db.batchesOf(farmId)

    override suspend fun totals(
        farmId: FarmId,
        batchId: BatchId,
    ): BatchTotals? = db.batchDao().totals(farmId.value, batchId.value)?.toTotals()

    /** Refusée seulement quand l'effectif d'aujourd'hui se déduit du départ (PRD §4, CA-10.6). */
    private fun Takeover.impossible(): TakeoverRefusal? =
        batch.stockedCount
            ?.takeIf { stock == null }
            ?.let { TakeoverRefusal(it, deaths, sale?.count ?: 0) }
            ?.takeIf { it.excess > 0 }

    private fun Takeover.totals(): List<HusbandryEntry> =
        listOfNotNull(deaths.takeIf { it > 0 }?.let { HusbandryEntry.Deaths(it) }, sale, costs)

    private fun Takeover.today(): List<HusbandryEntry> =
        listOfNotNull(meanWeightG?.let { HusbandryEntry.Weighing(WeighingSample.Estimated(it)) }, stock)
}

private const val BATCH_ENTITY = "batch"

internal fun refuse(refusal: HusbandryRefusal): Nothing = throw HusbandryRefusedException(refusal)

/** Le fuseau de la ferme : il date les gestes à son heure (ADR-006 §2). */
internal suspend fun WriteScope.zoneOf(farmId: FarmId): String =
    checkNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }.timeZone

internal suspend fun WriteScope.anyBatch(
    farmId: FarmId,
    batchId: BatchId,
): Batch = db.batchesOf(farmId).find { it.id == batchId } ?: refuse(HusbandryRefusal.UnknownBatch)

/** Le lot, s'il accepte encore une écriture (CA-13.2). */
internal suspend fun WriteScope.openBatch(
    farmId: FarmId,
    batchId: BatchId,
): Batch = anyBatch(farmId, batchId).also { if (it.closedOn != null) refuse(HusbandryRefusal.BatchClosed) }

/** Le bac a un lot actif. */
internal suspend fun WriteScope.occupied(
    farmId: FarmId,
    tankId: String,
): Boolean = db.batchesOf(farmId).any { it.details.tankId.value == tankId && it.closedOn == null }

private suspend fun WriteScope.insertBatch(
    farmId: FarmId,
    draft: BatchDraft,
    source: RecordSource,
): Batch {
    val tankId = draft.tankId.value
    activeTank(farmId, tankId)
    if (occupied(farmId, tankId)) refuse(HusbandryRefusal.TankOccupied)
    if (draft.stockedOn > localDate(now, zoneOf(farmId))) refuse(HusbandryRefusal.InTheFuture)
    val batch = Batch(BatchId.new(), farmId, draft, speciesId = db.farmDao().farm(farmId.value)?.speciesId)
    val stamp = stamp(source)
    val entity =
        BatchEntity(
            id = batch.id.value,
            farmId = farmId.value,
            tankId = tankId,
            stockedOn = draft.stockedOn.toString(),
            stockedCount = draft.stockedCount,
            stockedWeightG = draft.stockedWeightG,
            unitPriceMinor = draft.unitPrice?.minor,
            currency = draft.unitPrice?.currency?.code,
            targetWeightG = draft.targetWeightG,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
            speciesId = batch.speciesId,
        )
    batchWrites.insert(entity)
    saveTotals(BatchTotals().toEntity(batch))
    upsertOutbox(OutboxScope.Farm(farmId), BATCH_ENTITY, entity.id, before = null, after = entity.payload())
    return batch
}

private fun BatchEntity.payload(): JsonObject =
    buildJsonObject {
        put("v", ENTITY_PAYLOAD_VERSION)
        put("farmId", farmId)
        put("tankId", tankId)
        put("speciesId", speciesId)
        put("stockedOn", stockedOn)
        put("stockedCount", stockedCount)
        put("stockedWeightG", stockedWeightG)
        put("unitPriceMinor", unitPriceMinor)
        put("currency", currency)
        put("targetWeightG", targetWeightG)
        put("source", source)
        put("seq", seq)
    }

internal fun BatchEntity.toBatch(): Batch =
    Batch(
        id = BatchId.of(id),
        farmId = FarmId.of(farmId),
        details =
            BatchDraft(
                tankId = TankId.of(tankId),
                stockedOn = LocalDate.parse(stockedOn),
                stockedCount = stockedCount,
                stockedWeightG = stockedWeightG,
                unitPrice = unitPriceMinor?.let { Money(it, CurrencyCode.of(checkNotNull(currency))) },
                targetWeightG = targetWeightG,
            ),
        speciesId = speciesId,
    )
