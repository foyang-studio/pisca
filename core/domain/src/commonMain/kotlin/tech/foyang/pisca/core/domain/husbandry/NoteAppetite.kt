package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.Appetite

/** L'appétit noté en un geste après un repas (CA-22.1). Le dernier noté l'emporte ; noter le même ne réécrit rien. */
public class NoteAppetite(
    private val journal: HusbandryJournal,
) {
    /** @throws HusbandryRefusedException si ce repas n'a pas été donné. */
    public suspend operator fun invoke(
        day: DayPlan,
        meal: DayMeal,
        appetite: Appetite,
    ) {
        val fed = meal.fed ?: throw HusbandryRefusedException(HusbandryRefusal.UnknownEvent)
        if (meal.appetite == appetite) return
        journal.record(day.batch.farmId, day.batch.id, HusbandryEntry.Appetite(fed.id, appetite))
    }
}
