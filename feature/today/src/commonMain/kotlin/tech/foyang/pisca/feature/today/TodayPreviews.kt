package tech.foyang.pisca.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TodayPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TodayScreen(platform = "Aperçu", onSearch = {}, onHelp = {}) }
}
