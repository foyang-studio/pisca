package tech.foyang.pisca.core.designsystem.components

/** La place d'une tâche dans la journée (composants.md §4). */
public enum class TaskState {
    /** Passée et faite : atténuée, cochée. */
    PastDone,

    /** Maintenant : fond `surfaceContainerHighest` et repère latérite à gauche, « à toi de jouer ». */
    Now,

    /** En retard. */
    Late,

    /** Plus tard. */
    Upcoming,

    /** Sautée : barrée, avec son motif. */
    Skipped,
}
