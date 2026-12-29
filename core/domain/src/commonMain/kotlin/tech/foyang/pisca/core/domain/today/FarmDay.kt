package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.husbandry.DayMeal
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.model.Farm

/**
 * La journée d'une ferme, bac par bac (US-20).
 *
 * @property readAt le jour et l'heure de la ferme à la lecture.
 * @property units les unités de mesure de l'éleveur, celles qu'il n'emploie plus comprises : un repas passé peut en citer une.
 */
public data class FarmDay(
    val farm: Farm,
    val readAt: LocalDateTime,
    val tanks: List<TankDay>,
    val units: List<FeedingUnit>,
    private val weights: UnitWeights,
) {
    /** Les grammes de [quantity] à l'heure de [meal] ; inconnus tant que l'unité n'a pas de poids (CA-29.3). */
    public fun grams(
        meal: DayMeal,
        quantity: FeedQuantity,
    ): Reading<Long> = weights.grams(quantity, LocalDateTime(readAt.date, meal.planned.time))
}
