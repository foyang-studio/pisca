package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.model.species.MealParameters

/**
 * La quantité habituelle d'un repas « À satiété » (CA-20b.3), lue sur les `meals.habitLookbackDays` derniers jours :
 * - le repas de même rang, le dernier jour où il a été donné, la veille en général ;
 * - si le nombre de repas a changé depuis, le total du dernier jour complet, partagé à parts égales. Le reste va aux
 *   premiers repas : la somme est exacte. Un repas dont la part est nulle (moins de quantité que de repas) n'a pas
 *   d'habitude : proposer zéro ne se validerait pas.
 *
 * Ne comptent pas : un jour de refus et son lendemain, servi à moitié (les reprendre figerait la moitié), et rien
 * d'avant une pêche passée, qui a changé l'effectif.
 */
internal class MealHabit(
    private val meals: MealParameters,
) {
    /** La quantité et d'où elle vient ; `null` sans habitude. */
    fun of(
        request: MealPlanRequest,
        at: LocalDateTime,
        slot: MealSlot,
    ): Pair<FeedQuantity, MealBasis>? {
        val usable =
            request.history
                .filter { it.date.daysUntil(at.date) in 1..meals.habitLookbackDays.value }
                .filterNot { refused(request, it.date) || followsRefusal(request, it.date) }
                .filterNot { meal -> request.harvests.any { it.isOver(at) && !it.isOver(LocalDateTime(meal.date, meal.time)) } }
        val same = usable.filter { it.slot == slot }.maxByOrNull { it.date }
        val shared = lastCompleteDay(usable)
        return when {
            same != null && (shared == null || same.date >= shared.first) -> same.quantity to MealBasis.SameMeal(same.date)
            else -> shared?.let { (date, total) -> total.share(slot).takeUnless { it.isZero }?.to(MealBasis.SharedDay(date)) }
        }
    }

    /** Le dernier jour dont tous les repas prévus ont été donnés, et son total ; un total mêlant deux unités n'existe pas. */
    private fun lastCompleteDay(usable: List<FedMeal>): Pair<LocalDate, FeedQuantity>? =
        usable
            .groupBy { it.date }
            .filterValues { day -> day.distinctBy { it.slot }.size == day.size && day.all { it.slot.of == day.size } }
            .mapNotNull { (date, day) -> total(day.map { it.quantity })?.let { date to it } }
            .maxByOrNull { it.first }

    fun followsRefusal(
        request: MealPlanRequest,
        day: LocalDate,
    ): Boolean = request.history.any { it.appetite == Appetite.Refused && it.date.daysUntil(day) == 1 }

    fun refused(
        request: MealPlanRequest,
        day: LocalDate,
    ): Boolean = request.history.any { it.appetite == Appetite.Refused && it.date == day }
}
