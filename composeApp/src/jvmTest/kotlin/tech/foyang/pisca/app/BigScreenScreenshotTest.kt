package tech.foyang.pisca.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test

/** Tablette en paysage et en portrait, pliable déplié, pliable à moitié ouvert : l'écran entier, barre comprise. */
@OptIn(ExperimentalTestApi::class)
class BigScreenScreenshotTest {
    @Test
    fun bigScreens() {
        for ((name, size) in mapOf("foldable" to (673 to 841), "landscape" to LANDSCAPE, "portrait" to (800 to 1280))) {
            for (at in Destination.entries) {
                for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) {
                    capture("${name}_${at.name}", size, BigScreen(size.first, size.second, at), mode)
                }
            }
        }
    }

    @Test
    fun halfOpen() {
        for (at in Destination.entries) {
            capture("half_open_${at.name}", UPRIGHT, BigScreen(UPRIGHT.first, UPRIGHT.second, at, BigScreen.upright))
        }
        for (at in listOf(Destination.Tanks, Destination.Farm)) {
            capture("tabletop_${at.name}", FLAT, BigScreen(FLAT.first, FLAT.second, at, BigScreen.flat))
        }
    }

    /** Un texte très grossi prend toute la place : la fiche est seule. */
    @Test
    fun sheetAlone() {
        val screen = BigScreen(LANDSCAPE.first, LANDSCAPE.second, Destination.Tanks).apply { openSheet() }
        capture("landscape_sheet", LANDSCAPE, screen, ScreenPreviewMode.Largest)
    }

    @Test
    fun noTank() = capture("landscape_no_tank", LANDSCAPE, BigScreen(LANDSCAPE.first, LANDSCAPE.second, Destination.Tanks, empty = true))

    private fun capture(
        name: String,
        size: Pair<Int, Int>,
        screen: BigScreen,
        mode: ScreenPreviewMode = ScreenPreviewMode.Light,
    ) = runDesktopComposeUiTest(width = size.first, height = size.second) {
        setContent { screen.Show(mode) }
        waitForIdle()
        onRoot().captureRoboImage("src/jvmTest/snapshots/screens/${"${name}_${mode.name}".lowercase()}.png")
    }

    private companion object {
        val LANDSCAPE = 1280 to 800
        val UPRIGHT = 2 * BigScreen.FOLD to 900
        val FLAT = 800 to 2 * BigScreen.FOLD
    }
}
