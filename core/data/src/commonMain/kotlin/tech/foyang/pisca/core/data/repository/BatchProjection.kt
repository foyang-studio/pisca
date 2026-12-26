package tech.foyang.pisca.core.data.repository

import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.entity.UnitWeightEventEntity
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchTotals
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.model.FarmId

private val COUNTED = setOf(EntryKind.Deaths, EntryKind.Sale, EntryKind.Meal)

/** Les poids d'unité en vigueur de la ferme, dans l'ordre d'enregistrement. */
internal suspend fun PiscaDatabase.standingWeights(farmId: FarmId): List<UnitWeightEventEntity> {
    val rows = husbandryDao().unitWeights(farmId.value)
    val reversed = rows.mapNotNull { it.meta.reversesId }.toSet()
    return rows.filter { it.meta.reversesId == null && it.id !in reversed }
}

internal fun UnitWeightEventEntity.toWeight(): UnitWeight =
    UnitWeight(unitId, fullG, LocalDateTime.parse(effectiveFrom), feedId, appliesToPast)

private suspend fun WriteScope.unitWeights(farmId: FarmId) = UnitWeights(db.standingWeights(farmId).map { it.toWeight() })

/** Ajoute [entry] aux totaux du lot, ou l'en retire quand [sign] vaut -1. */
internal suspend fun WriteScope.addToTotals(
    batch: Batch,
    entry: HusbandryEntry,
    sign: Int,
) {
    if (entry.kind !in COUNTED) return
    val stored = checkNotNull(db.batchDao().totals(batch.farmId.value, batch.id.value)) { "Lot sans totaux : ${batch.id.value}" }
    saveTotals(stored.toTotals().add(entry, sign, unitWeights(batch.farmId)).toEntity(batch))
}

/**
 * Recalcule les totaux de tous les lots de la ferme depuis leurs événements. Un poids d'unité qui arrive ou qui s'annule
 * change les grammes de repas déjà donnés ; une restauration aussi passe par ici.
 */
internal suspend fun WriteScope.rebuildTotals(farmId: FarmId) {
    val weights = unitWeights(farmId)
    db.batchDao().batches(farmId.value).map { it.toBatch() }.forEach { batch ->
        val events = db.husbandryDao().events(farmId.value, batch.id.value, COUNTED).filterNot { it.reversed }
        saveTotals(events.fold(BatchTotals()) { totals, event -> totals.add(event.entry, 1, weights) }.toEntity(batch))
    }
}

private fun BatchTotals.add(
    entry: HusbandryEntry,
    sign: Int,
    weights: UnitWeights,
): BatchTotals =
    when (entry) {
        is HusbandryEntry.Deaths -> {
            copy(deaths = deaths + sign * entry.count)
        }

        is HusbandryEntry.Sale -> {
            entry.count?.let { copy(sold = sold + sign * it) } ?: copy(salesWithoutCount = salesWithoutCount + sign)
        }

        is HusbandryEntry.Meal -> {
            val meal = entry.meal
            val grams = weights.grams(meal.quantity, LocalDateTime(meal.date, meal.time), entry.feedId).valueOrNull
            if (grams == null) copy(mealsWithoutGrams = mealsWithoutGrams + sign) else copy(fedG = fedG + sign * grams)
        }

        else -> {
            this
        }
    }

internal fun BatchTotalsEntity.toTotals(): BatchTotals = BatchTotals(deaths, sold, salesWithoutCount, fedG, mealsWithoutGrams)

internal fun BatchTotals.toEntity(batch: Batch): BatchTotalsEntity =
    BatchTotalsEntity(batch.id.value, batch.farmId.value, deaths, sold, salesWithoutCount, fedG, mealsWithoutGrams)
