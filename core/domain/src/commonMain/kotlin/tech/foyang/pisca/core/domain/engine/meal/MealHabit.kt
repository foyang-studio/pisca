package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.model.species.MealParameters

/**
 * La quantité habituelle d'un repas « À satiété » (CA-20b.3) : celle du dernier jour où il a été donné, la veille en
 * général, en remontant de `meals.habitLookbackDays` jours au plus.
 * - Un jour de refus et son lendemain, servi à moitié, ne sont pas des habitudes : les reprendre figerait la moitié.
 * - Le même repas est celui de même rang, si le nombre de repas n'a pas changé. S'il a changé, rien n'est habituel :
 *   deux gros repas ne se reprennent pas tels quels parmi quatre.
 * - Une pêche passée entre-temps a changé l'effectif : rien d'avant elle ne compte.
 */
internal class MealHabit(
    private val meals: MealParameters,
) {
    fun of(
        request: MealPlanRequest,
        at: LocalDateTime,
        slot: MealSlot,
    ): FedMeal? =
        request.history
            .filter { it.date.daysUntil(at.date) in 1..meals.habitLookbackDays.value }
            .filter { it.slot == slot }
            .filterNot { refused(request, it.date) || followsRefusal(request, it.date) }
            .filterNot { meal -> request.harvests.any { it.isOver(at) && !it.isOver(LocalDateTime(meal.date, meal.time)) } }
            .maxByOrNull { it.date }

    fun followsRefusal(
        request: MealPlanRequest,
        day: LocalDate,
    ): Boolean = request.history.any { it.appetite == Appetite.Refused && it.date.daysUntil(day) == 1 }

    fun refused(
        request: MealPlanRequest,
        day: LocalDate,
    ): Boolean = request.history.any { it.appetite == Appetite.Refused && it.date == day }
}
