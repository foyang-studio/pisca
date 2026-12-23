package tech.foyang.pisca.core.designsystem.screen

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Fournit les trois lectures ([ScreenPreviewMode]) à une preview d'écran. */
public class ScreenPreviewModeProvider : PreviewParameterProvider<ScreenPreviewMode> {
    override val values: Sequence<ScreenPreviewMode> = ScreenPreviewMode.entries.asSequence()
}
