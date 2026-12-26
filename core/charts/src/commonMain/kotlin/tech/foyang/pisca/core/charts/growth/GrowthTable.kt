package tech.foyang.pisca.core.charts.growth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.charts.resources.Res
import tech.foyang.pisca.core.charts.resources.growth_beyond_table
import tech.foyang.pisca.core.charts.resources.growth_legend_to_check
import tech.foyang.pisca.core.charts.resources.growth_row_beyond_spoken
import tech.foyang.pisca.core.charts.resources.growth_row_forecast_exact_spoken
import tech.foyang.pisca.core.charts.resources.growth_row_forecast_spoken
import tech.foyang.pisca.core.charts.resources.growth_row_to_check_spoken
import tech.foyang.pisca.core.charts.resources.growth_row_weighing_spoken
import tech.foyang.pisca.core.charts.resources.growth_table_day
import tech.foyang.pisca.core.charts.resources.growth_table_forecast
import tech.foyang.pisca.core.charts.resources.growth_table_none
import tech.foyang.pisca.core.charts.resources.growth_table_range
import tech.foyang.pisca.core.charts.resources.growth_table_weighing
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.weight.formattedCycleDay
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.core.ui.weight.spokenCycleDay
import tech.foyang.pisca.core.ui.weight.spokenWeight

/**
 * « Voir en tableau » (ENF-5.7) : les mêmes données que la courbe, une ligne par jour qui a une valeur prévue ou une
 * pesée, et une par pesée quand un jour en a plusieurs, dans l'ordre de saisie. C'est la voie complète, à toutes les
 * tailles de texte ; chaque ligne se lit d'un trait avec TalkBack, la valeur prévue du jour comprise.
 */
@Composable
internal fun GrowthTable(
    series: GrowthSeries,
    modifier: Modifier = Modifier,
) {
    val limit = series.beyondTableLimit()
    Column(modifier = modifier.fillMaxWidth()) {
        TableRow(
            day = stringResource(Res.string.growth_table_day),
            forecast = stringResource(Res.string.growth_table_forecast),
            weighing = stringResource(Res.string.growth_table_weighing),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.semantics { heading() },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        series.tableLines().forEach { line ->
            val forecast = line.forecast
            val beyond = forecast != null && limit != null && forecast.grams.value > limit
            DayRow(line.day, forecast, line.weighing, beyond)
        }
    }
}

/** Une ligne du tableau : un jour, sa valeur prévue s'il en a une, et une de ses pesées. */
internal data class GrowthTableLine(
    val day: Int,
    val forecast: ForecastPoint?,
    val weighing: WeighingPoint?,
)

/**
 * Les lignes du tableau, par jour croissant. Un jour qui a deux pesées en donne deux lignes, dans l'ordre de la
 * liste (l'ordre de saisie) : aucune pesée n'en cache une autre.
 */
internal fun GrowthSeries.tableLines(): List<GrowthTableLine> {
    val forecastByDay = forecast.associateBy { it.day }
    val weighingsByDay = weighings.groupBy { it.day }
    return (forecastByDay.keys + weighingsByDay.keys).sorted().flatMap { day ->
        val ofDay = weighingsByDay[day]
        if (ofDay == null) {
            listOf(GrowthTableLine(day, forecastByDay[day], null))
        } else {
            ofDay.map { GrowthTableLine(day, forecastByDay[day], it) }
        }
    }
}

@Composable
private fun DayRow(
    day: Int,
    forecast: ForecastPoint?,
    weighing: WeighingPoint?,
    beyond: Boolean,
) {
    val spoken = rowSpoken(day, forecast, weighing, beyond)
    val none = stringResource(Res.string.growth_table_none)
    Column(Modifier.clearAndSetSemantics { contentDescription = spoken }) {
        TableRow(
            day = formattedCycleDay(day),
            forecast = forecast?.let { formattedWeight(it.grams.value) } ?: none,
            weighing = weighing?.let { formattedWeight(it.grams) } ?: none,
            style = MaterialTheme.typography.bodyMedium,
            forecastNote =
                forecast?.takeUnless { it.grams.isExact }?.let {
                    stringResource(Res.string.growth_table_range, formattedWeight(it.grams.low), formattedWeight(it.grams.high))
                },
            forecastTag = if (beyond) stringResource(Res.string.growth_beyond_table) else null,
            weighingTag = if (weighing?.toCheck == true) stringResource(Res.string.growth_legend_to_check) else null,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun TableRow(
    day: String,
    forecast: String,
    weighing: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    forecastNote: String? = null,
    forecastTag: String? = null,
    weighingTag: String? = null,
) {
    val note = MaterialTheme.typography.bodySmall
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = PiscaSpacing.space2),
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Text(day, style = style, modifier = Modifier.weight(1f))
        Column(Modifier.weight(1f)) {
            Text(forecast, style = style)
            forecastNote?.let { Text(it, style = note, color = variant) }
            forecastTag?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = variant) }
        }
        Column(Modifier.weight(1f)) {
            Text(weighing, style = style)
            weighingTag?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = PiscaTheme.domain.attention.color) }
        }
    }
}

/** La ligne lue d'un trait : « jour 12, prévu environ 235 grammes, entre 230 et 241 grammes, pesé 228 grammes ». */
@Composable
private fun rowSpoken(
    day: Int,
    forecast: ForecastPoint?,
    weighing: WeighingPoint?,
    beyond: Boolean,
): String {
    val parts =
        listOfNotNull(
            spokenCycleDay(day),
            forecast?.let {
                if (it.grams.isExact) {
                    stringResource(Res.string.growth_row_forecast_exact_spoken, spokenWeight(it.grams.value))
                } else {
                    stringResource(
                        Res.string.growth_row_forecast_spoken,
                        spokenWeight(it.grams.value),
                        spokenWeight(it.grams.low),
                        spokenWeight(it.grams.high),
                    )
                }
            },
            if (beyond) stringResource(Res.string.growth_row_beyond_spoken) else null,
            weighing?.let { stringResource(Res.string.growth_row_weighing_spoken, spokenWeight(it.grams)) },
            if (weighing?.toCheck == true) stringResource(Res.string.growth_row_to_check_spoken) else null,
        )
    return parts.joinToString(", ")
}
