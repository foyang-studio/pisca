package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test

/** R9 : chaque état de l'écran, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    private val species = RealSpecies.clarias

    @Test
    fun blank() = captureAll("stocking_blank", 1500) { StockingBlankPreview(it, species) }

    @Test
    fun underWay() = captureAll("stocking_under_way", 2200) { StockingUnderWayPreview(it, species) }

    @Test
    fun new() = captureAll("stocking_new", 1700) { StockingNewPreview(it, species) }

    @Test
    fun problems() = captureAll("stocking_problems", 3000) { StockingProblemsPreview(it, species) }

    @Test
    fun saved() = captureAll("stocking_saved", 1100) { StockingSavedPreview(it, species) }

    @Test
    fun occupied() = captureAll("stocking_occupied", 640) { StockingOccupiedPreview(it) }

    @Test
    fun unreadable() = captureAll("stocking_unreadable", 640) { StockingUnreadablePreview(it) }

    private fun captureAll(
        name: String,
        height: Int,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = ScreenPreviewMode.entries.forEach { mode ->
        runDesktopComposeUiTest(width = WIDTH, height = height) {
            setContent { content(mode) }
            onRoot().captureRoboImage("src/jvmTest/snapshots/screens/${name}_${mode.name.lowercase()}.png")
        }
    }

    private companion object {
        const val WIDTH = 360
    }
}
