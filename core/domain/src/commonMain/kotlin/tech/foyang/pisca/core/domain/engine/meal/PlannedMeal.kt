package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Reading

/**
 * Un repas du plan : son heure, la quantité proposée et la référence de ce repas en grammes entiers. L'une et l'autre
 * peuvent être inconnues : le champ reste alors vide, et l'écran dit ce qui manque.
 */
public data class PlannedMeal(
    val time: LocalTime,
    val quantity: Reading<FeedQuantity>,
    val referenceG: Reading<Long>,
    val basis: MealBasis,
)
