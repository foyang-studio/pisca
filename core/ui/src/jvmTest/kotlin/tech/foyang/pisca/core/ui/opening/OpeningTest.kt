package tech.foyang.pisca.core.ui.opening

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import kotlin.test.Test

/** L'hôte de l'ouverture, sur l'horloge de Compose (R7) : il ne rallonge rien et se retire de lui-même. */
@OptIn(ExperimentalTestApi::class)
class OpeningTest {
    @Test
    fun `la version courte se retire au plus tard à 700 ms`() =
        runDesktopComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                PiscaTheme {
                    Opening(
                        OpeningVersion.Short,
                        dataReady = true,
                        farmName = "",
                        versionName = "0.1.0",
                        Modifier,
                        clock = { mainClock.currentTime },
                    )
                }
            }
            onNodeWithContentDescription("Pisca").assertExists()
            mainClock.advanceTimeBy(SHORT_MAX)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
        }

    @Test
    fun `sans données, l'ouverture attend au lieu de se dévoiler`() =
        runDesktopComposeUiTest {
            mainClock.autoAdvance = false
            var ready by mutableStateOf(false)
            setContent {
                PiscaTheme {
                    Opening(
                        OpeningVersion.Short,
                        dataReady = ready,
                        farmName = "",
                        versionName = "0.1.0",
                        Modifier,
                        clock = { mainClock.currentTime },
                    )
                }
            }
            mainClock.advanceTimeBy(LONG_WAIT)
            onNodeWithContentDescription("Pisca").assertExists()
            ready = true
            mainClock.advanceTimeBy(HANDOFF_AND_FRAMES)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
        }

    @Test
    fun `un toucher avance le dévoilement`() =
        runDesktopComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                PiscaTheme {
                    Opening(
                        OpeningVersion.Long,
                        dataReady = true,
                        farmName = "",
                        versionName = "0.1.0",
                        Modifier,
                        clock = { mainClock.currentTime },
                    )
                }
            }
            mainClock.advanceTimeBy(FRAME)
            onNodeWithContentDescription("Pisca").performClick()
            mainClock.advanceTimeBy(HANDOFF_AND_FRAMES)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
        }

    private companion object {
        const val FRAME = 16L
        const val SHORT_MAX = 760L
        const val LONG_WAIT = 3_000L
        const val HANDOFF_AND_FRAMES = 300L
    }
}
