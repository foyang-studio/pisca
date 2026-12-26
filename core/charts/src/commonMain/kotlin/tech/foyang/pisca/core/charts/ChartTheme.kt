package tech.foyang.pisca.core.charts

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.VicoTheme
import tech.foyang.pisca.core.designsystem.PiscaTheme

/**
 * Le thème Vico unique de Pisca (composants.md §13) : couleurs, traits et texte tirés des tokens (R4). Chaque
 * graphique de core:charts se dessine dedans ; aucun ne choisit de couleur à lui.
 */
@Composable
internal fun PiscaChartTheme(content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val domain = PiscaTheme.domain
    val series = listOf(domain.water.color, domain.money.color, domain.success.color, domain.attention.color)
    val theme =
        remember(scheme, domain) {
            VicoTheme(
                candlestickCartesianLayerColors =
                    VicoTheme.CandlestickCartesianLayerColors(
                        bullish = domain.success.color,
                        neutral = scheme.onSurfaceVariant,
                        bearish = domain.attention.color,
                    ),
                columnCartesianLayerColors = series,
                lineColor = scheme.outlineVariant,
                textColor = scheme.onSurfaceVariant,
            )
        }
    ProvideVicoTheme(theme, content)
}

/** Les étiquettes d'axe et de repère : chiffres tabulaires, pour que les valeurs s'alignent (composants.md §13). */
@Composable
internal fun chartLabelStyle(): TextStyle =
    MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFeatureSettings = TABULAR_FIGURES,
    )

private const val TABULAR_FIGURES = "tnum"
