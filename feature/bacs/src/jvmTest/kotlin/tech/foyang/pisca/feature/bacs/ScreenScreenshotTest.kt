package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun tanks() = captureAll("tanks", PHONE) { TanksPreview(it) }

    /** Les grandes vues suivent la palette ; celle par défaut est déjà dans [tanks]. */
    @Test
    fun tanksPalettes() =
        (PiscaPalette.entries - PiscaPalette.Default).forEach { palette ->
            for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) {
                capture("tanks_${palette.name.lowercase()}_${mode.name.lowercase()}", PHONE) { TanksPalettePreview(palette, mode) }
            }
        }

    @Test
    fun noTank() = captureAll("tanks_none", PHONE) { NoTankPreview(it) }

    @Test
    fun tankDetail() = captureAll("tank", DETAIL) { TankDetailPreview(it) }

    @Test
    fun emptyTank() = captureAll("tank_empty", EMPTY) { EmptyTankPreview(it) }

    private fun captureAll(
        name: String,
        height: Int,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = ScreenPreviewMode.entries.forEach { mode -> capture("${name}_${mode.name.lowercase()}", height) { content(mode) } }

    private fun capture(
        name: String,
        height: Int,
        content: @Composable () -> Unit,
    ) = runDesktopComposeUiTest(width = WIDTH, height = height) {
        setContent(content)
        onRoot().captureRoboImage("src/jvmTest/snapshots/screens/$name.png")
    }

    private companion object {
        const val WIDTH = 360
        const val PHONE = 780
        const val EMPTY = 900
        const val DETAIL = 1300
    }
}
