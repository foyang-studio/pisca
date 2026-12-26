package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.feed.OverReferenceParameters
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * La règle A11 (CA-20b.4) : « À satiété », plus de `overReferencePct` au-dessus de la référence pendant
 * `consecutiveDays` jours de suite. La comparaison est stricte et exacte : 25 % pile ne compte pas.
 *
 * Aujourd'hui n'est pas fini : il ne compte que s'il dépasse déjà le seuil. Sinon tout se lit jusqu'à hier, pour que
 * le premier repas du matin n'éteigne pas la carte et ne fausse pas l'écart. Un jour sans saisie, ou en ration
 * calculée, coupe la suite et sort de l'écart : ne pas savoir n'est pas zéro.
 *
 * La référence est elle-même en doute au granulé de 6 mm (écart G6.1 ouvert) : peut-être trop forte, elle ferait
 * parler la règle trop tard.
 */
public class OverReferenceRule(
    private val parameters: OverReferenceParameters,
) {
    public fun evaluate(
        today: LocalDate,
        days: List<DailyFeed>,
        feedPricePerKg: Money,
    ): OverReference {
        val satiety = days.filter { it.mode == FeedingMode.Satiety }.associateBy { it.date }
        require(days.distinctBy { it.date }.size == days.size) { "un seul total par jour attendu" }
        val until = if (isOver(satiety[today])) today else back(today, 1)
        val streak = generateSequence(until) { back(it, 1) }.takeWhile { isOver(satiety[it]) }.count()
        val window = (0 until parameters.windowDays).mapNotNull { satiety[back(until, it)] }
        val given = window.sumOf { it.givenG }
        val reference = window.sumOf { it.referenceG }
        return OverReference(
            until = until,
            givenG = given,
            referenceG = reference,
            consecutiveDays = streak,
            triggered = streak >= parameters.consecutiveDays,
            stake = feedValue((given - reference).coerceAtLeast(0), feedPricePerKg),
        )
    }

    private fun isOver(day: DailyFeed?): Boolean =
        when {
            day == null -> false
            day.referenceG == 0L -> day.givenG > 0
            else -> parameters.overReferencePct.compareFraction((day.givenG - day.referenceG) * PERCENT, day.referenceG) > 0
        }

    private fun back(
        day: LocalDate,
        days: Int,
    ): LocalDate = day.minus(days, DateTimeUnit.DAY)

    private companion object {
        const val PERCENT = 100
    }
}
