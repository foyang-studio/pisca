package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.designsystem.screen.previewWallpaperSeed
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.ThemeMode

private val appearancePreviewState =
    AppearanceUiState(
        theme = ThemeMode.System,
        palette = PiscaPalette.Default,
        typePairing = PiscaTypePairing.Default,
        textScalePercent = 100,
    )

@Preview(widthDp = 360, heightDp = 1800)
@Composable
internal fun AppearancePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) {
        AppearanceContent(appearancePreviewState, highlight = null, dynamicSeed = null, actions = object : AppearanceActions {})
    }
}

/** Ouverte depuis la recherche « taille du texte » : la rubrique allumée, la palette dynamique offerte. */
@Preview(widthDp = 360, heightDp = 1800)
@Composable
internal fun AppearanceHighlightPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) {
        AppearanceContent(
            appearancePreviewState.copy(textScalePercent = 130, typePairing = PiscaTypePairing.Lisible),
            highlight = SettingKey.TextSize,
            dynamicSeed = previewWallpaperSeed,
            actions = object : AppearanceActions {},
        )
    }
}
