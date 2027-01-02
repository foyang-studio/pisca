package tech.foyang.pisca.core.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test
import kotlin.test.assertTrue

/** Ce qui est fait se lit encore au soleil : la coche le dit, le texte ne pâlit pas (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class DoneRowContrastTest {
    @Test
    fun `l'heure et le detail d'une ligne faite gardent chacun 4,5 pour 1`() {
        // Un texte à la fois : le plus lisible cacherait l'autre.
        for ((time, detail) in listOf("18 h" to "", "" to "Hier, 11 boîtes")) {
            for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) {
                runDesktopComposeUiTest(width = WIDTH, height = 120) {
                    setContent { ScreenPreviewFrame(mode) { TaskRow(time, "", detail, TaskState.PastDone, "fait") } }
                    val pixels = onRoot().captureToImage().toPixelMap()
                    val background = pixels[pixels.width - 1, pixels.height - 1]
                    // À droite, la coche a sa propre couleur.
                    val best = (0 until CHECK).maxOf { x -> (0 until pixels.height).maxOf { y -> contrast(pixels[x, y], background) } }
                    assertTrue(best >= TEXT, "$mode, « $time$detail » : $best")
                }
            }
        }
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Float = (maxOf(a.luminance(), b.luminance()) + FLARE) / (minOf(a.luminance(), b.luminance()) + FLARE)

    private companion object {
        const val WIDTH = 360
        const val CHECK = 300
        const val TEXT = 4.5f
        const val FLARE = 0.05f
    }
}
