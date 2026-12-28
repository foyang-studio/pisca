package tech.foyang.pisca.core.designsystem.water

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.components.previews.PreviewMode
import tech.foyang.pisca.core.designsystem.gallery.PaletteProvider
import kotlin.test.Test

/**
 * R9 : chaque preview de l'eau (composants.md §14 à §16), en clair, en sombre et à 200 %, puis dans les cinq palettes.
 * Images de référence enregistrées sous Ubuntu par le workflow roborazzi-record (ci.md §2).
 */
@OptIn(ExperimentalTestApi::class)
class WaterScreenshotTest {
    @Test
    fun tankShapes() = inEachMode("tank-shapes", height = 620) { TankShapesPreview(it) }

    @Test
    fun tankMaterials() = inEachMode("tank-materials", height = 780) { TankMaterialsPreview(it) }

    @Test
    fun waterHeader() = inEachMode("water-header", height = 560) { WaterHeaderPreview(it) }

    @Test
    fun dayDrops() = inEachMode("day-drops", height = 200) { DayDropsPreview(it) }

    @Test
    fun palettes() {
        for (palette in PaletteProvider().values) {
            capture("${palette.name}-light", PALETTE_HEIGHT) { WaterLightPreview(palette) }
            capture("${palette.name}-dark", PALETTE_HEIGHT) { WaterDarkPreview(palette) }
        }
    }

    private fun inEachMode(
        name: String,
        height: Int,
        content: @Composable (PreviewMode) -> Unit,
    ) {
        for (mode in PreviewMode.entries) {
            capture("$name-${mode.name.lowercase()}", if (mode == PreviewMode.Largest) height + LARGEST_EXTRA else height) { content(mode) }
        }
    }

    private fun capture(
        name: String,
        height: Int,
        content: @Composable () -> Unit,
    ) = runDesktopComposeUiTest(width = WIDTH, height = height) {
        setContent(content)
        onRoot().captureRoboImage("src/jvmTest/snapshots/water/$name.png")
    }

    private companion object {
        const val WIDTH = 400
        const val PALETTE_HEIGHT = 400
        const val LARGEST_EXTRA = 260
    }
}
