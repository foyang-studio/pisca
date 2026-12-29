package tech.foyang.pisca.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewPaletteProvider
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TodayContent(previewState, onSearch = {}, onHelp = {}) }
}

/** Aujourd'hui dans les cinq palettes : son eau, ses bacs et ses surfaces changent ensemble. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayLightPalettePreview(
    @PreviewParameter(ScreenPreviewPaletteProvider::class) palette: PiscaPalette,
) {
    ScreenPreviewFrame(ScreenPreviewMode.Light, palette) { TodayContent(previewState, onSearch = {}, onHelp = {}) }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayDarkPalettePreview(
    @PreviewParameter(ScreenPreviewPaletteProvider::class) palette: PiscaPalette,
) {
    ScreenPreviewFrame(ScreenPreviewMode.Dark, palette) { TodayContent(previewState, onSearch = {}, onHelp = {}) }
}

/** Aujourd'hui dans les cinq palettes : son eau, ses bacs et ses surfaces changent ensemble. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayLightPalettePreview(
    @PreviewParameter(ScreenPreviewPaletteProvider::class) palette: PiscaPalette,
) {
    ScreenPreviewFrame(ScreenPreviewMode.Light, palette) { TodayContent(previewState, onSearch = {}, onHelp = {}, onSettings = {}) }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayDarkPalettePreview(
    @PreviewParameter(ScreenPreviewPaletteProvider::class) palette: PiscaPalette,
) {
    ScreenPreviewFrame(ScreenPreviewMode.Dark, palette) { TodayContent(previewState, onSearch = {}, onHelp = {}, onSettings = {}) }
}

private val previewFarm = FarmId.new()

private val previewState =
    TodayUiState(
        loaded = true,
        farmName = "Ferme Mbouda",
        tanks =
            listOf(
                Tank(TankId.new(), previewFarm, "Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000, FeedingMode.Satiety),
                Tank(TankId.new(), previewFarm, "Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500, FeedingMode.Satiety),
            ),
    )
