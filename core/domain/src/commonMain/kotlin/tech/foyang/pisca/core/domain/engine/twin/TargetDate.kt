package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.LocalDate

/**
 * Quand le bac atteint son poids visé, vu d'aujourd'hui ([CycleCalendar.targetDate]). Jamais une date passée :
 * un poids estimé qui dépasse déjà le poids visé est [AlreadyReached], pas « vers » un jour d'avant.
 */
public sealed interface TargetDate {
    /** Le poids visé est atteint vers [on], aujourd'hui ou plus tard. */
    public data class Expected(
        val on: LocalDate,
    ) : TargetDate

    /** Le poids estimé aujourd'hui atteint déjà le poids visé. */
    public data object AlreadyReached : TargetDate

    /** La courbe tenue n'y va pas : le poids visé est au-delà de son dernier point. */
    public data object BeyondCurve : TargetDate
}
