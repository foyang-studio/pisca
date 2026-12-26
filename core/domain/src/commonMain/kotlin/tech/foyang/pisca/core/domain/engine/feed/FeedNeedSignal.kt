package tech.foyang.pisca.core.domain.engine.feed

/** Ce que le besoin d'aliment signale. */
public enum class FeedNeedSignal {
    /** L'indice que suppose la méthode 1 dépasse `fcr.bad` : la ration du pack nourrit plus que la croissance ne rend. */
    ImpliedFcrAboveBad,
}
