package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.map
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.Ration
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.SpeciesParameters
import kotlin.math.roundToLong

/**
 * Le plan de repas du jour (US-20, US-20b, US-22 à US-24, US-29). La date est donnée, jamais lue.
 * - « Ration calculée » : `biomasse × % × k_appétit / nombre de repas`, `k` lu sur les repas d'avant celui-ci.
 * - « À satiété » : la quantité habituelle de ce repas ([MealHabit]) ; sinon la ration calculée.
 * - « Mon pourcentage » : `biomasse × % / nombre de repas`, sans appétit ni économie.
 * - « Mes quantités » : celles de l'éleveur.
 *
 * Le nombre de repas est celui de l'éleveur, ou `nb_repas(W)` s'il n'a rien choisi (CA-29.2). Le lendemain d'un
 * « n'a pas mangé », la quantité proposée est réduite, quelle que soit la méthode. « À satiété » et « Mes quantités »
 * marchent sans effectif ; les autres disent ce qui manque (CA-29.5).
 */
public class MealPlanner(
    private val species: SpeciesParameters,
) {
    private val ration = RationEngine(species.ration, species.packVersion)
    private val appetite = AppetiteEngine(species.ration, species.appetite)
    private val fast = HarvestFast(species.harvestFast)
    private val habit = MealHabit(species.meals)

    public fun plan(request: MealPlanRequest): MealPlan {
        val waterC = request.measuredWaterTempC ?: request.farmWaterTempC ?: species.meals.defaultWaterTempC.value
        // Sans effectif, la ration d'un bac vide donne encore le granulé, le nombre de repas et les alertes du poids.
        val byWeight = ration(request, waterC, request.feeding.table)
        val reference = known(request, listOfNotNull(byWeight, ration(request, waterC, RationTable.Blended)).maxByOrNull { it.dailyG })
        return MealPlan(
            date = request.date,
            meals =
                if (request.fishCount ==
                    0L
                ) {
                    emptyList()
                } else {
                    meals(request, known(request, byWeight), reference, times(request.feeding, byWeight))
                },
            pelletMm = byWeight?.let { Reading.Known(it.pelletMm) } ?: Reading.unknown(Missing.MeanWeight),
            referenceG = reference.map { it.dailyG.roundToLong() },
            signals = signals(request),
            warnings = if (byWeight == null) ration.waterWarnings(waterC) else byWeight.warnings,
            packVersion = species.packVersion,
        )
    }

    private fun ration(
        request: MealPlanRequest,
        waterC: Double,
        table: RationTable,
    ): Ration? = request.weightG?.let { ration.recommend(request.fishCount ?: 0, it, waterC, FeedingPace.Normal, table) }

    private fun known(
        request: MealPlanRequest,
        byWeight: Ration?,
    ): Reading<Ration> {
        val missing =
            buildSet {
                if (request.fishCount == null) add(Missing.FishCount)
                if (byWeight == null) add(Missing.MeanWeight)
            }
        return if (byWeight == null || missing.isNotEmpty()) Reading.Unknown(missing) else Reading.Known(byWeight)
    }

    /** Les heures de l'éleveur, sinon celles du nombre de repas de ce poids, sinon le préréglage du pack. */
    private fun times(
        feeding: TankFeeding,
        byWeight: Ration?,
    ): List<LocalTime> =
        feeding.times.ifEmpty {
            if (byWeight == null) species.meals.defaultPreset.times else species.meals.defaultTimes.getValue(byWeight.meals)
        }

    private fun meals(
        request: MealPlanRequest,
        calculated: Reading<Ration>,
        reference: Reading<Ration>,
        times: List<LocalTime>,
    ): List<PlannedMeal> {
        val factor = if (habit.followsRefusal(request, request.date)) species.appetite.refusalNextDay.value else 1.0
        return times.mapIndexed { index, time ->
            val slot = MealSlot(index + 1, times.size)
            val harvest = fast.holding(LocalDateTime(request.date, time), request.harvests)
            val (quantity, basis) =
                if (harvest == null) {
                    proposed(request, calculated, time, slot, factor)
                } else {
                    Reading.Known(FeedQuantity.Grams(0)) to MealBasis.Fasting(harvest)
                }
            PlannedMeal(time, quantity, reference.map { (it.dailyG / slot.of).roundToLong() }, basis)
        }
    }

    private fun proposed(
        request: MealPlanRequest,
        calculated: Reading<Ration>,
        time: LocalTime,
        slot: MealSlot,
        factor: Double,
    ): Pair<Reading<FeedQuantity>, MealBasis> {
        // Un seul arrondi, après la réduction.
        fun ofDaily(dailyG: (Ration) -> Double) = calculated.map { FeedQuantity.Grams((dailyG(it) / slot.of * factor).roundToLong()) }
        val feeding = request.feeding
        return when (feeding.mode) {
            FeedingMode.Calculated -> {
                ofDaily { it.dailyG(appetite(request, time)) } to MealBasis.CalculatedRation
            }

            FeedingMode.OwnPercent -> {
                ofDaily { it.biomassG * feeding.chosenPct() / PERCENT } to MealBasis.OwnPercentage
            }

            FeedingMode.OwnQuantities -> {
                Reading.Known(feeding.ownQuantities[slot.rank - 1].times(factor)) to MealBasis.OwnQuantity
            }

            FeedingMode.Satiety -> {
                val habitual = habit.of(request, LocalDateTime(request.date, time), slot)
                if (habitual == null) {
                    ofDaily { it.dailyG } to MealBasis.ReferenceToAdjust
                } else {
                    Reading.Known(habitual.first.times(factor)) to habitual.second
                }
            }
        }
    }

    /** Présent : [TankFeeding] refuse « Mon pourcentage » sans son pourcentage. */
    @Suppress("UnsafeCallOnNullableType")
    private fun TankFeeding.chosenPct(): Double = ownPct!!

    private fun Ration.dailyG(k: Double): Double = biomassG * pctOfBiomass / PERCENT * k

    private fun appetite(
        request: MealPlanRequest,
        time: LocalTime,
    ): Double {
        val before = request.history.filter { it.date < request.date || (it.date == request.date && it.time < time) }
        return appetite.coefficient(before, request.feeding.pace)
    }

    private fun signals(request: MealPlanRequest): Set<MealPlanSignal> =
        buildSet {
            if (request.measuredWaterTempC == null) add(MealPlanSignal.AssumedTemperature)
            if (habit.refused(request, request.date)) add(MealPlanSignal.RefusedToday)
            if (habit.followsRefusal(request, request.date)) add(MealPlanSignal.ReducedAfterRefusal)
        }

    private companion object {
        const val PERCENT = 100
    }
}
