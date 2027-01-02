package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test

/** R9 : chaque état de l'écran, en entier, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    private val species = RealSpecies.clarias

    @Test
    fun blank() = captureAll("stocking_blank", 1500, largest = 2300) { StockingBlankPreview(it, species) }

    @Test
    fun underWay() = captureAll("stocking_under_way", 1700, largest = 3400) { StockingUnderWayPreview(it, species) }

    @Test
    fun new() = captureAll("stocking_new", 1500, largest = 2800) { StockingNewPreview(it, species) }

    @Test
    fun problems() = captureAll("stocking_problems", 2200, largest = 4400) { StockingProblemsPreview(it, species) }

    @Test
    fun saved() = captureAll("stocking_saved", 1100, largest = 1600) { StockingSavedPreview(it, species) }

    @Test
    fun occupied() = captureAll("stocking_occupied", 640, largest = 900) { StockingOccupiedPreview(it) }

    @Test
    fun unreadable() = captureAll("stocking_unreadable", 640) { StockingUnreadablePreview(it) }

    private fun captureAll(
        name: String,
        height: Int,
        largest: Int = height,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = ScreenPreviewMode.entries.forEach { mode ->
        runDesktopComposeUiTest(width = WIDTH, height = if (mode == ScreenPreviewMode.Largest) largest else height) {
            setContent { content(mode) }
            onRoot().captureRoboImage("src/jvmTest/snapshots/screens/${name}_${mode.name.lowercase()}.png")
        }
    }

    private companion object {
        const val WIDTH = 360
    }
}
