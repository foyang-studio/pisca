package tech.foyang.pisca.feature.stocking

/** Où en est l'écran d'un lot. */
public enum class StockingPhase {
    Loading,

    /** La ferme n'a pas pu être lue : on peut réessayer. */
    Unreadable,

    /** Le bac n'est pas, ou plus, en service. */
    Missing,

    /** Le bac a déjà un lot en cours (CA-11.2). */
    Occupied,
    Form,
    Saved,
}
