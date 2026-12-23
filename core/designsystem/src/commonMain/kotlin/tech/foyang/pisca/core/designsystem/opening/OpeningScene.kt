package tech.foyang.pisca.core.designsystem.opening

/** Ce que l'écran d'ouverture montre à un instant. */
public enum class OpeningScene {
    /** La reprise exacte du splash système : fond uni, icône de 160 dp au centre, signature en bas. */
    System,

    /** Le concept A « Goutte », joué sur la part [OpeningFrame.progress] du temps qui reste. */
    Animated,

    /** La composition finale, d'un coup, sans mouvement. */
    Static,
}
