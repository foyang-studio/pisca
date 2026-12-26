package tech.foyang.pisca.core.ui.opening

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import kotlin.test.Test
import kotlin.test.assertEquals

/** L'hôte de l'ouverture, sur l'horloge de Compose (R7) : il ne rallonge rien et se retire de lui-même. */
@OptIn(ExperimentalTestApi::class)
class OpeningTest {
    @Test
    fun `la version courte se retire 2 000 ms après le relais, pas avant`() =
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
            mainClock.advanceTimeBy(ALMOST)
            onNodeWithContentDescription("Pisca").assertExists()
            mainClock.advanceTimeBy(SHORT_MAX - ALMOST)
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

    @Test
    fun `une recréation après la fin ne rejoue pas l'ouverture`() =
        runDesktopComposeUiTest {
            mainClock.autoAdvance = false
            var shown by mutableStateOf(true)
            setContent {
                // Retirer puis remettre l'hôte sous le même SaveableStateProvider rejoue ce que fait une
                // recréation d'activité : l'état sauvé revient, le reste repart de zéro.
                val holder = rememberSaveableStateHolder()
                if (shown) {
                    holder.SaveableStateProvider("ouverture") {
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
                }
            }
            mainClock.advanceTimeBy(SHORT_MAX)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
            shown = false
            mainClock.advanceTimeBy(FRAME)
            shown = true
            mainClock.advanceTimeBy(FRAME)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
        }

    @Test
    fun `une recréation en cours reprend l'ouverture sans la rallonger`() =
        runDesktopComposeUiTest {
            mainClock.autoAdvance = false
            var shown by mutableStateOf(true)
            var seen = 0
            setContent {
                val holder = rememberSaveableStateHolder()
                if (shown) {
                    holder.SaveableStateProvider("ouverture") {
                        PiscaTheme {
                            Opening(
                                OpeningVersion.Short,
                                dataReady = true,
                                farmName = "",
                                versionName = "0.1.0",
                                Modifier,
                                clock = { mainClock.currentTime },
                                onSeen = { seen++ },
                            )
                        }
                    }
                }
            }
            mainClock.advanceTimeBy(MIDWAY)
            shown = false
            mainClock.advanceTimeBy(FRAME)
            shown = true
            mainClock.advanceTimeBy(FRAME)
            onNodeWithContentDescription("Pisca").assertExists()
            assertEquals(0, seen)
            mainClock.advanceTimeBy(SHORT_MAX - MIDWAY)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
            assertEquals(1, seen)
        }

    /** Joue [version], et rend le nombre de fois où elle a été dite « vue » au moment voulu. */
    private fun seen(
        version: OpeningVersion,
        play: ComposeUiTest.(count: () -> Int) -> Unit,
    ) = runDesktopComposeUiTest {
        mainClock.autoAdvance = false
        var seen = 0
        setContent {
            PiscaTheme {
                Opening(version, true, "", "0.1.0", Modifier, clock = { mainClock.currentTime }, onSeen = { seen++ })
            }
        }
        play { seen }
    }

    @Test
    fun `l'ouverture est vue quand elle finit, pas quand elle commence, et une seule fois`() =
        seen(OpeningVersion.Short) { count ->
            mainClock.advanceTimeBy(ALMOST)
            assertEquals(0, count())
            mainClock.advanceTimeBy(SHORT_MAX - ALMOST)
            assertEquals(1, count())
            mainClock.advanceTimeBy(SHORT_MAX)
            assertEquals(1, count())
        }

    @Test
    fun `un toucher qui l'abrège compte comme vue`() =
        seen(OpeningVersion.Long) { count ->
            mainClock.advanceTimeBy(FRAME)
            onNodeWithContentDescription("Pisca").performClick()
            mainClock.advanceTimeBy(HANDOFF_AND_FRAMES)
            assertEquals(1, count())
        }

    @Test
    fun `un lancement direct ne montre rien, donc rien n'est vu`() =
        seen(OpeningVersion.None) { count ->
            mainClock.advanceTimeBy(SHORT_MAX)
            onNodeWithContentDescription("Pisca").assertDoesNotExist()
            assertEquals(0, count())
        }

    private companion object {
        const val MIDWAY = 900L
        const val FRAME = 16L
        const val SHORT_MAX = 2_060L
        const val ALMOST = 1_900L
        const val LONG_WAIT = 3_000L
        const val HANDOFF_AND_FRAMES = 300L
    }
}
