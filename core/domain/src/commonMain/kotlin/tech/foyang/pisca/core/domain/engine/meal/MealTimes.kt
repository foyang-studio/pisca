package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import kotlin.time.Duration

/** Les heures de repas d'une journée, remplies d'un geste ; l'éleveur corrige ensuite chacune (CA-29.2). */
public object MealTimes {
    /** De [first] à [last] comprise, toutes les [interval]. Si l'intervalle ne tombe pas sur [last], on s'arrête avant. */
    public fun every(
        first: LocalTime,
        interval: Duration,
        last: LocalTime,
    ): List<LocalTime> {
        val step = interval.inWholeSeconds.toInt()
        require(interval.inWholeMinutes > 0 && first <= last) {
            "un intervalle d'une minute au moins et une dernière heure après la première attendus"
        }
        return (first.toSecondOfDay()..last.toSecondOfDay() step step).map(LocalTime::fromSecondOfDay)
    }
}
