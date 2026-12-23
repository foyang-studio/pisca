package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

/**
 * R9 : l'écran d'ouverture, concept A « Goutte » (ADR-004), à chacun de ses instants : l'image du splash
 * système au relais, la montée, la chute, l'impact, l'attente, le dévoilement, la version courte et la
 * composition fixe du mouvement réduit. Chaque image est une fonction du temps du processus.
 */
@OptIn(ExperimentalTestApi::class)
class OpeningScreenshotTest {
    @Test
    fun opening() =
        OpeningMomentProvider().values.forEach { moment ->
            runDesktopComposeUiTest(width = WIDTH, height = HEIGHT) {
                setContent { OpeningPreview(moment) }
                onRoot().captureRoboImage("src/jvmTest/snapshots/opening/${moment.name}.png")
            }
        }

    private companion object {
        const val WIDTH = 360
        const val HEIGHT = 780
    }
}
