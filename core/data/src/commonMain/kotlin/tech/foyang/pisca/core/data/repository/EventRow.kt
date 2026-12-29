package tech.foyang.pisca.core.data.repository

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.data.dao.HusbandryDao
import tech.foyang.pisca.core.data.entity.EventMeta
import tech.foyang.pisca.core.data.entity.MealEventEntity
import tech.foyang.pisca.core.data.entity.OpeningCostEventEntity
import tech.foyang.pisca.core.data.entity.SaleEventEntity
import tech.foyang.pisca.core.data.entity.WeighingEventEntity
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.MealReference
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.time.Instant

/** Une ligne d'une table d'événements, quelle que soit la table. */
internal data class EventRow(
    val id: String,
    val entry: HusbandryEntry,
    val meta: EventMeta,
)

/** Le jour, à l'heure de la ferme, d'un instant enregistré dans ce fuseau. */
internal fun localDate(
    at: Instant,
    zoneId: String,
): LocalDate = at.toLocalDateTime(TimeZone.of(zoneId)).date

/** Les événements de ces [kinds] dans l'ordre du journal ; les inverses n'y sont pas, leur original est marqué annulé. */
internal suspend fun HusbandryDao.events(
    farmId: String,
    batchId: String,
    kinds: Set<EntryKind>,
): List<HusbandryEvent> {
    val rows = kinds.flatMap { rows(farmId, batchId, it) }
    val reversed = rows.mapNotNull { it.meta.reversesId }.toSet()
    return rows
        .filter { it.meta.reversesId == null }
        .sortedWith(compareBy({ it.meta.occurredAt }, { it.meta.seq }))
        .map { row -> row.toEvent(reversed = row.id in reversed) }
}

internal fun EventRow.toEvent(reversed: Boolean): HusbandryEvent {
    val at = Instant.fromEpochMilliseconds(meta.occurredAt)
    return HusbandryEvent(PiscaId.of(id), entry, at, localDate(at, meta.zoneId), RecordSource.of(meta.source), reversed)
}

private suspend fun HusbandryDao.rows(
    farmId: String,
    batchId: String,
    kind: EntryKind,
): List<EventRow> =
    when (kind) {
        EntryKind.Meal -> {
            meals(farmId, batchId).map { EventRow(it.id, it.toEntry(), it.meta) }
        }

        EntryKind.Appetite -> {
            appetites(farmId, batchId).map {
                EventRow(it.id, HusbandryEntry.Appetite(PiscaId.of(it.mealId), appetiteOf(it.appetite)), it.meta)
            }
        }

        EntryKind.Deaths -> {
            deaths(farmId, batchId).map { EventRow(it.id, HusbandryEntry.Deaths(it.count, it.causeId), it.meta) }
        }

        EntryKind.Sale -> {
            sales(farmId, batchId).map { EventRow(it.id, it.toEntry(), it.meta) }
        }

        EntryKind.Weighing -> {
            weighings(farmId, batchId).map { EventRow(it.id, HusbandryEntry.Weighing(it.toSample()), it.meta) }
        }

        EntryKind.Count -> {
            counts(farmId, batchId).map { EventRow(it.id, HusbandryEntry.Count(it.count, it.partial), it.meta) }
        }

        EntryKind.StockDeclaration -> {
            declarations(farmId, batchId).map {
                EventRow(it.id, HusbandryEntry.StockDeclared(it.low?.rangeTo(checkNotNull(it.high))), it.meta)
            }
        }

        EntryKind.OpeningCosts -> {
            openingCosts(farmId, batchId).map { EventRow(it.id, it.toEntry(), it.meta) }
        }

        EntryKind.Closure -> {
            closures(farmId).filter { it.batchId == batchId }.map {
                EventRow(it.id, HusbandryEntry.Closure(it.remainder?.let(::remainderOf)), it.meta)
            }
        }
    }

private fun MealEventEntity.toEntry(): HusbandryEntry.Meal {
    val quantity =
        grams?.let { FeedQuantity.Grams(it) } ?: FeedQuantity.Units(checkNotNull(halfUnits), checkNotNull(unitId))
    return HusbandryEntry.Meal(
        meal =
            FedMeal(
                date = LocalDate.parse(plannedDate),
                time = LocalTime.parse(plannedTime),
                slot = MealSlot(rank, mealsOfDay),
                quantity = quantity,
                mode = checkNotNull(FeedingMode.of(mode)) { "Mode d'alimentation inconnu : $mode" },
                pace = paceOf(pace),
            ),
        feedId = feedId,
        reference = referenceG?.let { MealReference(it, checkNotNull(packVersion)) },
    )
}

private fun SaleEventEntity.toEntry(): HusbandryEntry.Sale =
    HusbandryEntry.Sale(count, weightG, totalMinor?.let { Money(it, CurrencyCode.of(checkNotNull(currency))) }, countEstimated)

private fun OpeningCostEventEntity.toEntry(): HusbandryEntry.OpeningCosts {
    val code = CurrencyCode.of(currency)
    return HusbandryEntry.OpeningCosts(feedBags, Money(bagPriceMinor, code), Money(otherMinor, code))
}

private fun WeighingEventEntity.toSample(): WeighingSample =
    estimatedMeanG?.let { WeighingSample.Estimated(it) }
        ?: gramsEach?.let { each -> WeighingSample.OneByOne(each.split(GRAMS_SEPARATOR).map { it.toLong() }) }
        ?: WeighingSample.Together(checkNotNull(count), checkNotNull(totalG))

internal const val GRAMS_SEPARATOR: String = ","
