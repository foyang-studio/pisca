package tech.foyang.pisca.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test

/** R9 : chaque écran de la feature, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun today() = captureAll("today", TODAY) { TodayPreview(it) }

    /** L'eau suit la palette (V5a) : la palette par défaut est déjà dans [today]. */
    @Test
    fun todayPalettes() =
        (PiscaPalette.entries - PiscaPalette.Default).forEach { palette ->
            val name = palette.name.lowercase()
            capture("today_${name}_light", TODAY) { TodayLightPalettePreview(palette) }
            capture("today_${name}_dark", TODAY) { TodayDarkPalettePreview(palette) }
        }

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
        const val TODAY = 780
    }
}
