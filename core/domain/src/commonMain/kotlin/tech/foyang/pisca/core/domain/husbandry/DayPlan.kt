package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.MealPlan
import tech.foyang.pisca.core.domain.engine.meal.TankFeeding
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimate

/**
 * La journée d'un lot : ses repas prévus, ceux déjà donnés, et ce qui a servi à les calculer.
 *
 * @property outsidePlan les repas donnés aujourd'hui qui n'ont plus de place au plan : l'éleveur a réduit leur nombre
 *   dans la journée. Ils comptent toujours.
 */
public data class DayPlan(
    val batch: Batch,
    val feeding: TankFeeding,
    val stock: StockReading,
    val weight: WeightEstimate,
    val plan: MealPlan,
    val meals: List<DayMeal>,
    val outsidePlan: List<HusbandryEvent>,
)
