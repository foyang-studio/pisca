package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La vie de l'eau dans le temps (ADR-016 : huit secondes, puis plus rien hors de l'écran), et ce que disent les gouttes. */
@OptIn(ExperimentalTestApi::class)
class WaterLifeTest {
    private var focused by mutableStateOf(true)
    private var running by mutableStateOf(true)
    private val window =
        object : WindowInfo {
            override val isWindowFocused get() = focused
        }

    @Test
    fun `l'eau vit huit secondes, puis s'arrete`() =
        water { clock ->
            mainClock.advanceTimeBy(LIFE - MARGIN)
            assertTrue(clock().turn in 0.9f..0.999f, "arrêtée trop tôt : ${clock().turn}")
            mainClock.advanceTimeBy(2 * MARGIN)
            assertEquals(1f, clock().turn)
        }

    @Test
    fun `hors de l'ecran l'eau s'arrete, et reprend ou elle en etait`() =
        water { clock ->
            mainClock.advanceTimeBy(LIFE / 4)
            focus(false)
            val left = clock().turn
            mainClock.advanceTimeBy(LIFE)
            assertEquals(left, clock().turn, "l'eau continue sans personne pour la voir")
            focus(true)
            assertTrue(clock().turn in left..left + 0.05f, "l'eau saute de $left à ${clock().turn}")
            mainClock.advanceTimeBy(LIFE / 4)
            assertTrue(clock().turn > left + 0.05f, "l'eau ne reprend pas : ${clock().turn}")
        }

    @Test
    fun `un tour fini repart au retour`() =
        water { clock ->
            mainClock.advanceTimeBy(LIFE + MARGIN)
            focus(false)
            focus(true)
            mainClock.advanceTimeBy(LIFE / 4)
            assertTrue(clock().turn in 0.05f..0.5f, "l'eau ne repart pas : ${clock().turn}")
        }

    @Test
    fun `une eau qui attend ne bouge pas, puis repart d'ou elle en etait`() {
        running = false
        water { clock ->
            mainClock.advanceTimeBy(LIFE / 4)
            assertEquals(0f, clock().turn, "l'eau vit alors qu'une autre a la main")
            running = true
            mainClock.advanceTimeBy(LIFE / 4)
            running = false
            repeat(2) { mainClock.advanceTimeByFrame() }
            val left = clock().turn
            assertTrue(left > 0.05f, "l'eau n'est pas partie : $left")
            mainClock.advanceTimeBy(LIFE / 4)
            assertEquals(left, clock().turn)
        }
    }

    /** La couleur ne suffit pas (ENF-5.6) : l'état de chaque goutte se dit, et l'heure seule ne se répète pas. */
    @Test
    fun `chaque goutte dit son etat`() =
        runDesktopComposeUiTest {
            val drops =
                listOf(
                    DayDrop("7 h", TaskState.PastDone, "7 heures, fait"),
                    DayDrop("12 h", TaskState.Now, "12 heures, à faire maintenant"),
                )
            setContent { Themed { DayDrops(drops) } }
            for (drop in drops) {
                onNodeWithContentDescription(drop.spokenText).assertExists()
                onAllNodes(hasText(drop.time)).assertCountEquals(0)
            }
        }

    /** À 200 %, là où six gouttes tiendraient tout juste sur une ligne, deux heures voisines gardent un écart. */
    @Test
    fun `les heures ne se touchent pas en grand texte`() =
        runDesktopComposeUiTest {
            val drops = (1..6).map { DayDrop("${2 * it + 9} h", TaskState.Upcoming, "goutte $it") }
            setContent { Themed(TextScaleTokens.MAX_COMBINED) { DayDrops(drops, Modifier.width(340.dp)) } }
            val boxes = drops.map { onNodeWithContentDescription(it.spokenText).fetchSemanticsNode().boundsInRoot }
            val gaps = boxes.zipWithNext().filter { (a, b) -> a.top == b.top }.map { (a, b) -> b.left - a.right }
            assertTrue(gaps.isNotEmpty() && gaps.all { it >= 8f }, "$gaps")
        }

    private fun water(check: ComposeUiTest.(() -> WaterClock) -> Unit) =
        runDesktopComposeUiTest {
            lateinit var clock: WaterClock
            mainClock.autoAdvance = false
            setContent { CompositionLocalProvider(LocalWindowInfo provides window) { Themed { clock = rememberWaterClock(running) } } }
            check { clock }
        }

    private fun ComposeUiTest.focus(value: Boolean) {
        focused = value
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
    }

    @Composable
    private fun Themed(
        textScale: Float = TextScaleTokens.DEFAULT,
        content: @Composable () -> Unit,
    ) = ConfiguredPiscaTheme(
        palette = PiscaPalette.Default,
        typePairing = PiscaTypePairing.Default,
        darkTheme = false,
        textScale = textScale,
        reducedMotion = false,
        dynamicSeed = null,
        content = content,
    )

    private companion object {
        const val LIFE = 8_000L
        const val MARGIN = 200L
    }
}
