package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.valueOrNull
import kotlin.time.Instant

/**
 * « Nourri » (US-21, US-27) : un geste enregistre la quantité proposée, ou celle que l'éleveur a corrigée. Le repas porte
 * sa place au plan, la méthode du bac et la référence du moment. Il se défait par [HusbandryJournal.reverse].
 */
public class MarkFed(
    private val journal: HusbandryJournal,
) {
    /**
     * @param quantity la quantité réellement donnée ; `null` pour celle qui est proposée.
     * @param at quand il l'a été ; `null` pour maintenant. Un repas noté après coup porte l'heure que l'éleveur confirme.
     * @throws HusbandryRefusedException si ce repas est déjà marqué (CA-21.4), ou sans quantité à enregistrer.
     */
    public suspend operator fun invoke(
        day: DayPlan,
        meal: DayMeal,
        quantity: FeedQuantity? = null,
        feedId: String? = null,
        at: Instant? = null,
    ): HusbandryEvent {
        val given = quantity ?: meal.planned.quantity.valueOrNull
        if (given == null || given.isZero) throw HusbandryRefusedException(HusbandryRefusal.NoQuantity)
        val entry =
            HusbandryEntry.Meal(
                meal = FedMeal(day.plan.date, meal.planned.time, meal.slot, given, day.feeding.mode, day.feeding.pace),
                feedId = feedId,
                reference =
                    meal.planned.referenceG.valueOrNull
                        ?.let { MealReference(it, day.plan.packVersion) },
            )
        return journal.record(day.batch.farmId, day.batch.id, entry, at)
    }
}
