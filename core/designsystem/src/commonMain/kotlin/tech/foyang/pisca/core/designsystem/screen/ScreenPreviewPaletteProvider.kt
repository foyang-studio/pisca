package tech.foyang.pisca.core.designsystem.screen

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette

/** Fournit les cinq palettes à une preview d'écran : l'eau des écrans suit la palette. */
public class ScreenPreviewPaletteProvider : PreviewParameterProvider<PiscaPalette> {
    override val values: Sequence<PiscaPalette> = PiscaPalette.entries.asSequence()
}
