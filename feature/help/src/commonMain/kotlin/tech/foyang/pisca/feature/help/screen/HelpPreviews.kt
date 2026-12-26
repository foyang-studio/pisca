package tech.foyang.pisca.feature.help.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.feature.help.HelpArticles

@Preview(widthDp = 360, heightDp = 1200)
@Composable
internal fun HelpPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { HelpScreen(onOpen = {}, onBack = {}) }
}

/** L'article de l'apparence : étapes, astuce, réglages liés et voir aussi. */
@Preview(widthDp = 360, heightDp = 1600)
@Composable
internal fun HelpArticlePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { HelpArticleScreen(HelpArticles.article("appearance") ?: HelpArticles.all.first(), onOpen = {}, onBack = {}) }
}
