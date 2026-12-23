package tech.foyang.pisca.core.designsystem.components

/** L'état d'un repas (composants.md §3). */
public enum class FeedState {
    /** À l'heure : bouton plein. */
    Due,

    /** Plus tard : bouton icône tonal ; l'heure est déjà dans la colonne de gauche. */
    Upcoming,

    /** En retard : plein, avec un liseré latérite et le retard écrit. */
    Late,

    /** Enregistré : carte `success.container`, coche. */
    Done,

    /** Aucun bac actif. */
    Disabled,
}
