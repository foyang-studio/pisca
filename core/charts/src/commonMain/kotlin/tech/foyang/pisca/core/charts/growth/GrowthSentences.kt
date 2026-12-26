package tech.foyang.pisca.core.charts.growth

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.charts.resources.Res
import tech.foyang.pisca.core.charts.resources.growth_note_single
import tech.foyang.pisca.core.charts.resources.growth_summary_beyond
import tech.foyang.pisca.core.charts.resources.growth_summary_forecast
import tech.foyang.pisca.core.charts.resources.growth_summary_single
import tech.foyang.pisca.core.charts.resources.growth_summary_to_check
import tech.foyang.pisca.core.charts.resources.growth_summary_weighings
import tech.foyang.pisca.core.charts.resources.growth_title_faster
import tech.foyang.pisca.core.charts.resources.growth_title_forecast_only
import tech.foyang.pisca.core.charts.resources.growth_title_on_track
import tech.foyang.pisca.core.charts.resources.growth_title_single
import tech.foyang.pisca.core.charts.resources.growth_title_slower
import tech.foyang.pisca.core.charts.resources.growth_title_weighings_only
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.weight.formattedCycleDay
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.core.ui.weight.spokenCycleDay
import tech.foyang.pisca.core.ui.weight.spokenWeight
import kotlin.math.absoluteValue

/**
 * La phrase-titre : elle dit la conclusion que la courbe montre (« Ton lot grossit 8 % moins vite que prévu »).
 * L'écart vient de core:domain (CA-12.4) ; sans écart, la phrase dit ce qui manque. Une seule pesée ne donne pas
 * de vitesse : le titre dit alors le poids mesuré et le jour (« Première pesée : 228 g, J12 »), écrits ou, si
 * [spoken], lus par TalkBack.
 */
@Composable
internal fun growthTitle(
    series: GrowthSeries,
    spoken: Boolean = false,
): String {
    val gap = series.gapPercent
    val single = series.weighings.singleOrNull()
    return when {
        series.weighings.isEmpty() -> {
            stringResource(Res.string.growth_title_forecast_only)
        }

        single != null && spoken -> {
            stringResource(Res.string.growth_title_single, spokenWeight(single.grams), spokenCycleDay(single.day))
        }

        single != null -> {
            stringResource(Res.string.growth_title_single, formattedWeight(single.grams), formattedCycleDay(single.day))
        }

        series.forecast.isEmpty() || gap == null -> {
            stringResource(Res.string.growth_title_weighings_only)
        }

        gap < 0 -> {
            stringResource(Res.string.growth_title_slower, PiscaNumbers.percent(gap.absoluteValue.toLong()))
        }

        gap > 0 -> {
            stringResource(Res.string.growth_title_faster, PiscaNumbers.percent(gap.toLong()))
        }

        else -> {
            stringResource(Res.string.growth_title_on_track)
        }
    }
}

/**
 * Le résumé lu par TalkBack à la place du tracé (ENF-5.7) : la tendance (la phrase-titre), la pesée la plus basse,
 * la plus haute et la dernière, puis les pesées à vérifier et la sortie de la table. Sans pesée, le début et la fin
 * de la courbe prévue.
 */
@Composable
internal fun growthSummary(series: GrowthSeries): String {
    val title = growthTitle(series, spoken = true)
    val weighings = series.weighings
    val main =
        when {
            weighings.size > 1 -> {
                val lowest = weighings.minBy { it.grams }
                val highest = weighings.maxBy { it.grams }
                val last = weighings.last()
                stringResource(
                    Res.string.growth_summary_weighings,
                    title,
                    spokenWeight(lowest.grams),
                    spokenCycleDay(lowest.day),
                    spokenWeight(highest.grams),
                    spokenCycleDay(highest.day),
                    spokenWeight(last.grams),
                    spokenCycleDay(last.day),
                )
            }

            weighings.size == 1 -> {
                stringResource(Res.string.growth_summary_single, title, stringResource(Res.string.growth_note_single))
            }

            else -> {
                val first = series.forecast.first()
                val end = series.forecast.last()
                stringResource(
                    Res.string.growth_summary_forecast,
                    title,
                    spokenWeight(first.grams.value),
                    spokenCycleDay(first.day),
                    spokenWeight(end.grams.value),
                    spokenCycleDay(end.day),
                )
            }
        }
    val toCheck = weighings.count { it.toCheck }
    val checkSentence = if (toCheck > 0) pluralStringResource(Res.plurals.growth_summary_to_check, toCheck, toCheck) else null
    val limit = series.beyondTableLimit()
    val beyondSentence = limit?.let { stringResource(Res.string.growth_summary_beyond, spokenWeight(it)) }
    return listOfNotNull(main, checkSentence, beyondSentence).joinToString(" ")
}

/** La limite de la table, si la courbe prévue la dépasse : alors seulement elle est marquée. */
internal fun GrowthSeries.beyondTableLimit(): Long? = tableLimitGrams?.takeIf { limit -> forecast.any { it.grams.high > limit } }
