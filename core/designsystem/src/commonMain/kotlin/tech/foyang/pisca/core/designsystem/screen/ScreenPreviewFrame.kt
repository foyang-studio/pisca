package tech.foyang.pisca.core.designsystem.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/**
 * Le cadre d'une preview d'écran, pour les features : l'accord par défaut, la lecture et la palette
 * demandées, un fond d'écran simulé pour la palette dynamique. Les tests d'image s'en servent (R9).
 */
@Composable
public fun ScreenPreviewFrame(
    mode: ScreenPreviewMode,
    palette: PiscaPalette = PiscaPalette.Default,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val fontScale = if (mode == ScreenPreviewMode.Largest) TextScaleTokens.MAX_COMBINED else 1f
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        ConfiguredPiscaTheme(
            palette = palette,
            typePairing = PiscaTypePairing.Default,
            darkTheme = mode == ScreenPreviewMode.Dark,
            textScale = TextScaleTokens.DEFAULT,
            reducedMotion = true,
            dynamicSeed = DynamicColorTokens.previewSeed,
        ) {
            Surface(color = MaterialTheme.colorScheme.background, content = content)
        }
    }
}
