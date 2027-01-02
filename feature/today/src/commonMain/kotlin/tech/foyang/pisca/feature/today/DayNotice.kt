package tech.foyang.pisca.feature.today

import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent

/** Ce que l'écran répond à un geste, en bas, pendant quelques secondes. */
public sealed interface DayNotice {
    /** Un repas vient d'être enregistré : il se défait encore d'un geste (CA-21.3). */
    public data class Fed(
        val key: MealKey,
        val tankName: String,
        val quantity: FeedQuantity,
        val batch: Batch,
        val event: HusbandryEvent,
    ) : DayNotice

    /** L'heure dite n'est pas encore arrivée : rien n'est enregistré. */
    public data object InFuture : DayNotice

    /** Le geste n'a pas été enregistré. */
    public data object Failed : DayNotice
}
