package tech.foyang.pisca.core.charts.growth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.charts.PiscaChartTheme
import tech.foyang.pisca.core.charts.resources.Res
import tech.foyang.pisca.core.charts.resources.growth_empty
import tech.foyang.pisca.core.charts.resources.growth_error
import tech.foyang.pisca.core.charts.resources.growth_note_single
import tech.foyang.pisca.core.charts.resources.growth_retry
import tech.foyang.pisca.core.charts.resources.growth_show_chart
import tech.foyang.pisca.core.charts.resources.growth_show_table
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.GrowthChart
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * La courbe de croissance d'un lot (composants.md §13, fiche bac, M2) : la phrase-titre dit la conclusion, le tracé
 * la montre (courbe prévue et sa bande de fourchette, pesées en points), « Voir en tableau » donne les mêmes données
 * en liste. TalkBack lit un résumé à la place du tracé (ENF-5.7).
 *
 * Le graphique reçoit des séries déjà calculées (R5) : il n'en calcule aucune.
 *
 * @param onRetry si donné, l'état d'erreur propose « Réessayer ».
 * @param initiallyAsTable ouvre la vue en tableau (previews, préférence d'affichage).
 */
@Composable
public fun GrowthChart(
    state: GrowthChartState,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    initiallyAsTable: Boolean = false,
) {
    PiscaChartTheme {
        when (state) {
            GrowthChartState.Empty -> {
                GrowthMessage(stringResource(Res.string.growth_empty), modifier)
            }

            GrowthChartState.Failed -> {
                GrowthMessage(stringResource(Res.string.growth_error), modifier, onRetry)
            }

            is GrowthChartState.Shown -> {
                if (state.series.forecast.isEmpty() && state.series.weighings.isEmpty()) {
                    GrowthMessage(stringResource(Res.string.growth_empty), modifier)
                } else {
                    GrowthContent(state.series, modifier, initiallyAsTable)
                }
            }
        }
    }
}

@Composable
private fun GrowthContent(
    series: GrowthSeries,
    modifier: Modifier,
    initiallyAsTable: Boolean,
) {
    var asTable by rememberSaveable { mutableStateOf(initiallyAsTable) }
    val summary = growthSummary(series)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        val spokenTitle = growthTitle(series, spoken = true)
        Text(
            growthTitle(series),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier =
                Modifier.semantics {
                    heading()
                    contentDescription = spokenTitle
                },
        )
        if (series.weighings.size == 1) {
            Text(
                stringResource(Res.string.growth_note_single),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (asTable) {
            GrowthTable(series)
        } else {
            GrowthPlot(series, Modifier.fillMaxWidth().height(GrowthChart.height).clearAndSetSemantics { contentDescription = summary })
            GrowthLegend(series)
        }
        TextButton(onClick = { asTable = !asTable }) {
            Text(stringResource(if (asTable) Res.string.growth_show_chart else Res.string.growth_show_table))
        }
    }
}

/** Les états sans tracé : aucune donnée, ou erreur. Le cadre garde la hauteur du graphique, pour que l'écran ne saute pas. */
@Composable
private fun GrowthMessage(
    message: String,
    modifier: Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Box(modifier = modifier.fillMaxWidth().heightIn(min = GrowthChart.height), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            Text(
                message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            onRetry?.let { retry -> TextButton(onClick = retry) { Text(stringResource(Res.string.growth_retry)) } }
        }
    }
}
