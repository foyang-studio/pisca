package tech.foyang.pisca.core.designsystem.opening

/** La version de l'écran d'ouverture que joue une situation (identite.md §5.2). */
public enum class OpeningVersion {
    /** Première ouverture, et la première après une mise à jour : 1 400 ms au plus, dévoilement compris. */
    Long,

    /** Ouverture courante : 700 ms au plus. */
    Short,

    /** Mouvement réduit : la composition finale d'un coup, fond uni, puis un fondu. */
    Static,

    /** Notification, raccourci, lien profond : pas d'écran d'ouverture, l'écran visé paraît dès ses données. */
    None,
}
