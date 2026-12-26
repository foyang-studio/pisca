package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.RecordSource
import kotlin.time.Instant

public class RoomHusbandryJournal(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : HusbandryJournal {
    override suspend fun record(
        farmId: FarmId,
        batchId: BatchId,
        entry: HusbandryEntry,
        at: Instant?,
        source: RecordSource,
    ): HusbandryEvent {
        val opening = entry is HusbandryEntry.OpeningCosts || (entry is HusbandryEntry.Sale && entry.total != null)
        require(!opening || source == RecordSource.Takeover) { "de l'argent hors de la reprise : il arrive en M3" }
        // À trancher avant l'écran de vente : ce que devient l'effectif après une vente du jour au kilo, sans nombre.
        require(entry !is HusbandryEntry.Sale || entry.count != null || source == RecordSource.Takeover) { "vente du jour sans nombre" }
        return writer.write {
            val batch = batchOf(farmId, batchId)
            val occurredAt = at ?: now
            checkDate(batch, entry, occurredAt)
            checkEntry(batch, entry)
            insertEvent(batch, entry, EventOrigin(occurredAt, source))
        }
    }

    override suspend fun reverse(
        farmId: FarmId,
        batchId: BatchId,
        event: HusbandryEvent,
    ) {
        writer.write {
            val batch = batchOf(farmId, batchId)
            // Relu en base : la correction répète ce qui a été enregistré, pas ce que l'appelant en a gardé.
            val stored = standing(batch, event.entry.kind).find { it.id == event.id } ?: refuse(HusbandryRefusal.UnknownEvent)
            insertEvent(batch, stored.entry, EventOrigin(now, RecordSource.Entry, reversesId = stored.id.value))
        }
    }

    override suspend fun events(
        farmId: FarmId,
        batchId: BatchId,
        kinds: Set<EntryKind>,
    ): List<HusbandryEvent> = db.husbandryDao().events(farmId.value, batchId.value, kinds)

    private suspend fun WriteScope.batchOf(
        farmId: FarmId,
        batchId: BatchId,
    ): Batch = db.batchDao().batch(farmId.value, batchId.value)?.toBatch() ?: refuse(HusbandryRefusal.UnknownBatch)

    private suspend fun WriteScope.standing(
        batch: Batch,
        kind: EntryKind,
    ): List<HusbandryEvent> = db.husbandryDao().events(batch.farmId.value, batch.id.value, setOf(kind)).filterNot { it.reversed }

    private suspend fun WriteScope.checkDate(
        batch: Batch,
        entry: HusbandryEntry,
        at: Instant,
    ) {
        val zone = zoneOf(batch.farmId)
        val days = listOfNotNull(localDate(at, zone), (entry as? HusbandryEntry.Meal)?.meal?.date)
        if (at > now || days.max() > localDate(now, zone)) refuse(HusbandryRefusal.InTheFuture)
        if (days.min() < batch.details.stockedOn) refuse(HusbandryRefusal.BeforeStocking)
    }

    private suspend fun WriteScope.checkEntry(
        batch: Batch,
        entry: HusbandryEntry,
    ) {
        if (entry is HusbandryEntry.Meal) checkMeal(batch, entry)
        if (entry is HusbandryEntry.Appetite && standing(batch, EntryKind.Meal).none { it.id == entry.mealId }) {
            refuse(HusbandryRefusal.UnknownEvent)
        }
    }

    private suspend fun WriteScope.checkMeal(
        batch: Batch,
        entry: HusbandryEntry.Meal,
    ) {
        val quantity = entry.meal.quantity
        if (quantity is FeedQuantity.Units && db.batchDao().units(batch.farmId.value).none { it.id == quantity.unitId }) {
            refuse(HusbandryRefusal.UnknownUnit)
        }
        // CA-21.4 : un repas par lot, jour et rang. Relu dans la transaction, donc deux gestes simultanés ne passent pas.
        val fed = standing(batch, EntryKind.Meal).mapNotNull { (it.entry as? HusbandryEntry.Meal)?.meal }
        if (fed.any { it.date == entry.meal.date && it.slot.rank == entry.meal.slot.rank }) refuse(HusbandryRefusal.MealAlreadyFed)
    }
}
