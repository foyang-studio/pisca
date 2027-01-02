package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.domain.engine.meal.MealPlan
import tech.foyang.pisca.core.domain.engine.meal.MealPlanRequest
import tech.foyang.pisca.core.domain.engine.meal.MealPlanner
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimate
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimator
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.tank.ReadTankFeeding
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.species.SpeciesParameters

/**
 * La journée d'un lot (US-20, US-20b, US-29), relue depuis son journal et les réglages de son bac. L'écran et la
 * notification du repas passent par ici (CA-27.2).
 *
 * Le poids moyen vient de la dernière pesée, sinon de la courbe du pack (CA-29.5), recalée sur le poids
 * dit à la mise en charge s'il est connu. Sans relevé d'eau ni pêche prévue
 * enregistrés, la température est celle du pack et le plan le signale (CA-20.4).
 */
public class ReadDayPlan(
    private val journal: HusbandryJournal,
    private val feeding: ReadTankFeeding,
    species: SpeciesParameters,
) {
    private val planner = MealPlanner(species)
    private val stock = StockEstimator(species.mortality)
    private val weight = WeightEstimator(species.growth.defaultCurve, species.twin)

    /** [today] est le jour à l'heure de la ferme. Un lot clôturé n'a plus de journée à nourrir. */
    public suspend operator fun invoke(
        tank: Tank,
        batch: Batch,
        today: LocalDate,
    ): DayPlan {
        require(batch.farmId == tank.farmId && batch.details.tankId == tank.id) { "un lot et son bac attendus" }
        require(batch.closedOn == null) { "un lot actif attendu" }
        val events = journal.events(batch.farmId, batch.id)
        val fish = stock.read(batch, events, today)
        val mean = meanWeight(batch, events, today)
        val settings = feeding(tank)
        val plan =
            planner.plan(
                MealPlanRequest(
                    date = today,
                    fishCount = fish.fish.valueOrNull?.value,
                    weightG = mean.centralG,
                    feeding = settings,
                    history = events.fedMeals(),
                ),
            )
        val fed = events.filter { event -> !event.reversed && event.meal?.date == today }
        return DayPlan(
            batch = batch,
            feeding = settings,
            stock = fish,
            weight = mean,
            plan = plan,
            meals = dayMeals(plan, fed, events),
            outsidePlan = fed.filter { event -> event.meal?.let { it.slot.rank > plan.meals.size } == true },
        )
    }

    private fun dayMeals(
        plan: MealPlan,
        fed: List<HusbandryEvent>,
        events: List<HusbandryEvent>,
    ): List<DayMeal> {
        val appetites = events.appetites()
        return plan.meals.mapIndexed { index, planned ->
            val slot = MealSlot(index + 1, plan.meals.size)
            val event = fed.find { it.meal?.slot?.rank == slot.rank }
            DayMeal(slot, planned, event, event?.let { appetites[it.id] })
        }
    }

    /** Après un recul de l'horloge, le poids se lit au jour de la dernière pesée, comme l'effectif. */
    private fun meanWeight(
        batch: Batch,
        events: List<HusbandryEvent>,
        today: LocalDate,
    ): WeightEstimate {
        val last = events.weighings(batch.details.stockedOn).lastOrNull()
        val day = batch.details.stockedOn.daysUntil(today)
        return weight.estimate(maxOf(day, last?.day ?: 0), last, batch.details.stockedWeightG?.toDouble())
    }

    private val HusbandryEvent.meal get() = (entry as? HusbandryEntry.Meal)?.meal
}
