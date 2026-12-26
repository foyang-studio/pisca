package tech.foyang.pisca.core.charts.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/** Les trois lectures d'un graphique que chaque preview montre : clair, sombre, et texte à 200 % (ENF-5). */
internal enum class ChartPreviewMode { Light, Dark, Largest }

internal class ChartPreviewModeProvider : PreviewParameterProvider<ChartPreviewMode> {
    override val values: Sequence<ChartPreviewMode> = ChartPreviewMode.entries.asSequence()
}

/**
 * Le cadre d'une preview de graphique : le thème de Pisca dans la lecture demandée, mouvement réduit pour que le
 * tracé soit entier dès la première image (les images de référence ne dépendent pas de l'horloge).
 */
@Composable
internal fun ChartPreviewFrame(
    mode: ChartPreviewMode,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val fontScale = if (mode == ChartPreviewMode.Largest) TextScaleTokens.MAX_COMBINED else TextScaleTokens.DEFAULT
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        PiscaTheme(darkTheme = mode == ChartPreviewMode.Dark, reducedMotion = true) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxWidth().padding(PiscaSpacing.space4)) { content() }
            }
        }
    }
}
