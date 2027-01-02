package tech.foyang.pisca.core.domain.feeding

/** Ce que trouve l'écran de la méthode en s'ouvrant. */
public sealed interface FeedingOpening {
    /** Le bac n'est pas, ou plus, en service dans cette ferme. */
    public data object Missing : FeedingOpening

    /** Aucun pack ne connaît l'espèce : sans son modèle, aucune méthode ne se propose. */
    public data object NoModel : FeedingOpening

    public data class Ready(
        val desk: FeedingDesk,
    ) : FeedingOpening
}
