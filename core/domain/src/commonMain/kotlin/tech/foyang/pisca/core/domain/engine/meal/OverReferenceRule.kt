package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.feed.OverReferenceParameters
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * La règle A11 (CA-20b.4, CA-29.6) : dans toutes les méthodes sauf « Ration calculée », plus de `overReferencePct`
 * au-dessus de la référence pendant `consecutiveDays` jours de suite. La comparaison est stricte et exacte : 25 % pile
 * ne compte pas. [settings] remplace les seuils proposés, ou coupe la carte.
 *
 * Aujourd'hui n'est pas fini : il ne compte que s'il dépasse déjà le seuil. Sinon tout se lit jusqu'à hier, pour que
 * le premier repas du matin n'éteigne pas la carte et ne fausse pas l'écart. Un jour sans saisie, ou en ration
 * calculée, coupe la suite et sort de l'écart : ne pas savoir n'est pas zéro.
 *
 * Un jour nourri dont la quantité ou la référence est inconnue rend la règle inconnue s'il est aujourd'hui ou l'un des
 * `consecutiveDays` derniers jours, sauf si les autres suffisent à la déclencher. Plus ancien, il sort de l'écart.
 *
 * La référence reste sur la table mélangée, même si l'app propose la table de terrain : sur celle-ci, une éleveuse à
 * satiété verrait la carte sans cesse. Pour les alevins de quelques grammes, c'est la table de terrain qui donne le
 * plus : la référence la suit alors, sinon l'app reprocherait à l'éleveur d'avoir suivi sa proposition. Peut-être
 * trop forte au granulé de 6 mm (écart G6.1 ouvert), elle peut faire parler la règle trop tard.
 */
public class OverReferenceRule(
    proposed: OverReferenceParameters,
    private val settings: OverReferenceSettings = OverReferenceSettings(),
) {
    private val parameters = settings.applyTo(proposed)

    public fun evaluate(
        today: LocalDate,
        days: List<DailyFeed>,
        feedPricePerKg: Money,
    ): OverReferenceReading {
        require(days.distinctBy { it.date }.size == days.size) { "un seul total par jour attendu" }
        val judged = days.filter { it.mode != FeedingMode.Calculated }.associateBy { it.date }
        val measured = judged.values.mapNotNull(::measured).associateBy { it.date }
        val until = if (isOver(measured[today])) today else back(today, 1)
        val streak = generateSequence(until) { back(it, 1) }.takeWhile { isOver(measured[it]) }.count()
        val triggered = streak >= parameters.consecutiveDays
        val recent = (0 until parameters.consecutiveDays).map { back(until, it) } + today
        val missing = recent.mapNotNull { judged[it] }.flatMap { missing(it.givenG) + missing(it.referenceG) }.toSet()
        val window = (0 until parameters.windowDays).mapNotNull { measured[back(until, it)] }
        val given = window.sumOf { it.givenG }
        val reference = window.sumOf { it.referenceG }
        return when {
            !settings.enabled -> {
                OverReferenceReading.Off
            }

            !triggered && missing.isNotEmpty() -> {
                OverReferenceReading.Unknown(missing)
            }

            else -> {
                OverReferenceReading.Known(
                    OverReference(
                        until = until,
                        givenG = given,
                        referenceG = reference,
                        consecutiveDays = streak,
                        triggered = triggered,
                        stake = feedValue((given - reference).coerceAtLeast(0), feedPricePerKg),
                    ),
                )
            }
        }
    }

    private fun OverReferenceSettings.applyTo(proposed: OverReferenceParameters): OverReferenceParameters {
        val days = consecutiveDays ?: proposed.consecutiveDays
        return OverReferenceParameters(overReferencePct ?: proposed.overReferencePct, days, maxOf(proposed.windowDays, days))
    }

    private fun measured(day: DailyFeed): Measured? {
        val given = day.givenG.valueOrNull
        val reference = day.referenceG.valueOrNull
        return if (given == null || reference == null) null else Measured(day.date, given, reference)
    }

    private fun missing(reading: Reading<Long>): Set<Missing> = (reading as? Reading.Unknown)?.missing.orEmpty()

    private fun isOver(day: Measured?): Boolean =
        when {
            day == null -> false
            day.referenceG == 0L -> day.givenG > 0
            else -> parameters.overReferencePct.compareFraction((day.givenG - day.referenceG) * PERCENT, day.referenceG) > 0
        }

    private fun back(
        day: LocalDate,
        days: Int,
    ): LocalDate = day.minus(days, DateTimeUnit.DAY)

    private class Measured(
        val date: LocalDate,
        val givenG: Long,
        val referenceG: Long,
    )

    private companion object {
        const val PERCENT = 100
    }
}
