package tech.foyang.pisca.core.designsystem.components.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/** Les trois lectures d'un composant que chaque preview montre : clair, sombre, et texte à 200 % (ENF-5). */
internal enum class PreviewMode { Light, Dark, Largest }

internal class PreviewModeProvider : PreviewParameterProvider<PreviewMode> {
    override val values: Sequence<PreviewMode> = PreviewMode.entries.asSequence()
}

/** Le cadre d'une preview de composant : la palette par défaut, la lecture demandée, une colonne espacée. */
@Composable
internal fun PreviewFrame(
    mode: PreviewMode,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val fontScale = if (mode == PreviewMode.Largest) TextScaleTokens.MAX_COMBINED else 1f
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        ConfiguredPiscaTheme(
            palette = PiscaPalette.Default,
            typePairing = PiscaTypePairing.Default,
            darkTheme = mode == PreviewMode.Dark,
            textScale = TextScaleTokens.DEFAULT,
            reducedMotion = false,
            dynamicSeed = DynamicColorTokens.previewSeed,
        ) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(PiscaSpacing.space4),
                    verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
                    content = content,
                )
            }
        }
    }
}
