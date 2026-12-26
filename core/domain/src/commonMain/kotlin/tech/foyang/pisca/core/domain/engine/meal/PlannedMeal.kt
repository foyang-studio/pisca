package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime

/** Un repas du plan : son heure, la quantité proposée et la référence de ce repas, en grammes entiers. */
public data class PlannedMeal(
    val time: LocalTime,
    val grams: Long,
    val referenceG: Long,
    val basis: MealBasis,
)
