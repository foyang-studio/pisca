package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Le cas de base de G12 : 238 poissons de 600 g, eau à 28 °C, le 9 décembre 2026, sur le pack réel. Les deux réglages
 * choisissent la table mélangée ; `ProposedTableGoldenTest` couvre l'éleveur qui n'a rien choisi.
 */
internal object MealFixtures {
    val species = RealSpeciesPack.parameters
    val planner = MealPlanner(species)
    val today = LocalDate(2026, 12, 9)
    val audrey = TankFeeding(FeedingMode.Satiety, species.meals.defaultPreset.times, table = RationTable.Blended)
    val calculated = TankFeeding(FeedingMode.Calculated, table = RationTable.Blended)
    val yesterdayAtSatiety = listOf(7 to 2_070L, 11 to 1_980L, 15 to 2_160L, 19 to 1_890L)

    fun day(offset: Int): LocalDate = today.plus(offset, DateTimeUnit.DAY)

    fun request(
        feeding: TankFeeding,
        history: List<FedMeal> = emptyList(),
        harvests: List<PlannedHarvest> = emptyList(),
        date: LocalDate = today,
    ) = MealPlanRequest(date, 238, 600.0, feeding, measuredWaterTempC = 28.0, history = history, harvests = harvests)

    fun satietyDay(
        date: LocalDate,
        refusedAtHour: Int? = null,
        quantities: List<Pair<Int, Long>> = yesterdayAtSatiety,
    ) = quantities.map { (hour, grams) ->
        FedMeal(
            date,
            LocalTime(hour, 0),
            // Le rang au plan d'Audrey, même quand les autres repas du jour n'ont pas été saisis.
            MealSlot(yesterdayAtSatiety.indexOfFirst { it.first == hour } + 1, yesterdayAtSatiety.size),
            FeedQuantity.Grams(grams),
            FeedingMode.Satiety,
            appetite = if (hour == refusedAtHour) Appetite.Refused else null,
        )
    }

    /** Des repas en ration calculée, un par jour en finissant hier, dans l'ordre des appétits donnés. */
    fun calculatedMeals(
        vararg appetites: Appetite?,
        pace: FeedingPace = FeedingPace.Normal,
    ) = appetites.mapIndexed { index, appetite ->
        FedMeal(
            day(index - appetites.size),
            LocalTime(8, 0),
            MealSlot(1, 2),
            FeedQuantity.Grams(2_093),
            FeedingMode.Calculated,
            pace,
            appetite,
        )
    }

    /** Un repas du plan dont tout est connu, en grammes. */
    fun planned(
        time: LocalTime,
        grams: Long,
        referenceG: Long,
        basis: MealBasis,
    ) = PlannedMeal(time, Reading.Known(FeedQuantity.Grams(grams)), Reading.Known(referenceG), basis)

    fun PlannedMeal.grams() = (quantity.valueOrNull as FeedQuantity.Grams).grams

    fun MealPlan.grams() = meals.map { it.grams() }
}
