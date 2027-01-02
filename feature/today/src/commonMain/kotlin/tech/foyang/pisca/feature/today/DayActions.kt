package tech.foyang.pisca.feature.today

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity

/** Les gestes de la journée. */
public interface DayActions {
    /** Ouvre le détail d'un repas ; `null` le ferme. */
    public fun open(key: MealKey?)

    /** Un pas de plus ou de moins, sans rien enregistrer (CA-20b.3). */
    public fun adjust(
        key: MealKey,
        up: Boolean,
    )

    /**
     * « Nourri ». [quantity] : celle du bouton si elle est `null`. [at] : l'heure dite par l'éleveur ; sans elle, maintenant,
     * ou l'heure prévue pour un repas noté après coup. Sans quantité connue, le détail s'ouvre pour la demander.
     */
    public fun feed(
        key: MealKey,
        quantity: FeedQuantity? = null,
        at: LocalTime? = null,
    )

    public fun note(
        key: MealKey,
        appetite: Appetite,
    )

    /** Défait un « Nourri » : pendant qu'il s'annonce, comme plus tard. */
    public fun undo(key: MealKey)

    /** Relit la journée. */
    public fun refresh()
}

/** Une journée qui se regarde seulement. */
internal object NoDayActions : DayActions {
    override fun open(key: MealKey?) = Unit

    override fun adjust(
        key: MealKey,
        up: Boolean,
    ) = Unit

    override fun feed(
        key: MealKey,
        quantity: FeedQuantity?,
        at: LocalTime?,
    ) = Unit

    override fun note(
        key: MealKey,
        appetite: Appetite,
    ) = Unit

    override fun undo(key: MealKey) = Unit

    override fun refresh() = Unit
}
