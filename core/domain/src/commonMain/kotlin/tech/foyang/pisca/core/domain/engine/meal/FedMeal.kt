package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Un repas donné : son jour, son heure **au plan** (pas celle du geste), sa place [slot] au plan de ce jour, la
 * quantité réelle, et l'appétit noté, s'il l'a été. [mode] et [pace] sont ceux du bac à ce repas : ils disent ce que
 * l'appétit observé apprend.
 */
public data class FedMeal(
    val date: LocalDate,
    val time: LocalTime,
    val slot: MealSlot,
    val quantity: FeedQuantity,
    val mode: FeedingMode,
    val pace: FeedingPace = FeedingPace.Normal,
    val appetite: Appetite? = null,
) {
    init {
        require(!quantity.isZero) { "un repas donné a une quantité positive" }
    }
}
