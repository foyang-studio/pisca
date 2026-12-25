package tech.foyang.pisca.core.charts.growth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.charts.resources.Res
import tech.foyang.pisca.core.charts.resources.growth_legend_forecast
import tech.foyang.pisca.core.charts.resources.growth_legend_to_check
import tech.foyang.pisca.core.charts.resources.growth_legend_weighing
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.GrowthChart
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke

/**
 * La légende de la courbe : chaque série a sa marque et son libellé, jamais la couleur seule (ENF-5.6). Elle passe
 * à la ligne quand le texte grandit. Le résumé TalkBack la reprend : elle reste lisible, mais rien n'y est nouveau.
 */
@Composable
internal fun GrowthLegend(
    series: GrowthSeries,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val domain = PiscaTheme.domain
    val band = domain.water.band.copy(alpha = GrowthChart.BAND_OPACITY)
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
    ) {
        if (series.forecast.isNotEmpty()) {
            LegendItem(stringResource(Res.string.growth_legend_forecast)) {
                drawRect(band)
                drawLine(
                    domain.water.color,
                    Offset(0f, center.y),
                    Offset(size.width, center.y),
                    PiscaStroke.emphasis.toPx(),
                    StrokeCap.Round,
                )
            }
        }
        if (series.weighings.any { !it.toCheck }) {
            LegendItem(stringResource(Res.string.growth_legend_weighing)) {
                drawCircle(scheme.onSurface, radius = GrowthChart.point.toPx() / 2)
            }
        }
        if (series.weighings.any { it.toCheck }) {
            LegendItem(stringResource(Res.string.growth_legend_to_check)) {
                val ring = GrowthChart.flaggedRing.toPx()
                drawCircle(domain.attention.color, radius = (GrowthChart.flaggedPoint.toPx() - ring) / 2, style = Stroke(ring))
            }
        }
    }
}

@Composable
private fun LegendItem(
    label: String,
    mark: DrawScope.() -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Canvas(Modifier.size(GrowthChart.flaggedPoint), onDraw = mark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
