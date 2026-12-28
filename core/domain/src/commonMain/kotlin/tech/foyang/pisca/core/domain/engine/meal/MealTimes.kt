package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.model.species.MealParameters
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * Les heures de repas d'une journée, remplies d'un geste ; l'éleveur corrige ensuite chacune, sans borne (CA-29.2). Seul
 * ce remplissage a un intervalle minimal, `meals.minIntervalMinutes`.
 */
public class MealTimes(
    private val meals: MealParameters,
) {
    /** De [first] à [last] comprise, toutes les [interval]. Si l'intervalle ne tombe pas sur [last], on s'arrête avant. */
    public fun every(
        first: LocalTime,
        interval: Duration,
        last: LocalTime,
    ): List<LocalTime> {
        val step = interval.inWholeSeconds.toInt()
        require(interval >= meals.minIntervalMinutes.value.minutes) { "intervalle trop court pour un remplissage : $interval" }
        require(first <= last) { "une dernière heure après la première attendue" }
        return (first.toSecondOfDay()..last.toSecondOfDay() step step).map(LocalTime::fromSecondOfDay)
    }
}
