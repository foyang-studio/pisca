package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.Ration
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.SpeciesParameters
import kotlin.math.roundToLong

/**
 * Le plan de repas du jour (US-20, US-20b, US-22 à US-24). La date est donnée, jamais lue.
 * - « Ration calculée » : `biomasse × % × k_appétit / nb_repas(W)`, `k` lu sur les repas d'avant celui-ci.
 * - « À satiété » : les horaires de l'éleveuse, et la quantité du même repas la veille ; sinon la référence.
 *
 * Le lendemain d'un « n'a pas mangé », la quantité est réduite dans les deux modes. « À satiété », le jour d'après
 * ne repart pas de cette quantité réduite, mais du dernier jour qui ne l'était pas : la baisse dure un jour.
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
        val reference = ration.recommend(request.fishCount, request.weightG, waterC, FeedingPace.Normal)
        return MealPlan(
            date = request.date,
            meals = if (request.fishCount == 0L) emptyList() else times(request.feeding, reference).let { meals(request, reference, it) },
            pelletMm = reference.pelletMm,
            referenceG = reference.dailyG.roundToLong(),
            signals = signals(request),
            warnings = reference.warnings,
            packVersion = species.packVersion,
        )
    }

    private fun times(
        feeding: TankFeeding,
        reference: Ration,
    ): List<LocalTime> =
        when (feeding.mode) {
            FeedingMode.Satiety -> feeding.satietyTimes
            FeedingMode.Calculated -> feeding.calculatedTimes[reference.meals] ?: species.meals.defaultTimes.getValue(reference.meals)
        }.sorted()

    private fun meals(
        request: MealPlanRequest,
        reference: Ration,
        times: List<LocalTime>,
    ): List<PlannedMeal> {
        val perMealG = reference.dailyG / times.size
        val factor = if (habit.followsRefusal(request, request.date)) species.appetite.refusalNextDay.value else 1.0
        return times.mapIndexed { index, time ->
            val harvest = fast.holding(LocalDateTime(request.date, time), request.harvests)
            val (grams, basis) =
                when {
                    harvest != null -> 0.0 to MealBasis.Fasting(harvest)
                    request.feeding.mode == FeedingMode.Calculated -> calculated(request, reference, time) to MealBasis.CalculatedRation
                    else -> proposed(request, perMealG, time, MealSlot(index + 1, times.size))
                }
            PlannedMeal(time, (grams * factor).roundToLong(), perMealG.roundToLong(), basis)
        }
    }

    private fun calculated(
        request: MealPlanRequest,
        reference: Ration,
        time: LocalTime,
    ): Double {
        val before = request.history.filter { it.date < request.date || (it.date == request.date && it.time < time) }
        val dailyG = reference.biomassG * reference.pctOfBiomass / 100 * appetite.coefficient(before, request.feeding.pace)
        return dailyG / reference.meals
    }

    private fun proposed(
        request: MealPlanRequest,
        referenceG: Double,
        time: LocalTime,
        slot: MealSlot,
    ): Pair<Double, MealBasis> {
        val meal = habit.of(request, LocalDateTime(request.date, time), slot)
        return if (meal == null) referenceG to MealBasis.ReferenceToAdjust else meal.grams.toDouble() to MealBasis.SameMeal(meal.date)
    }

    private fun signals(request: MealPlanRequest): Set<MealPlanSignal> =
        buildSet {
            if (request.measuredWaterTempC == null) add(MealPlanSignal.AssumedTemperature)
            if (habit.refused(request, request.date)) add(MealPlanSignal.RefusedToday)
            if (habit.followsRefusal(request, request.date)) add(MealPlanSignal.ReducedAfterRefusal)
        }
}
