package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Une seule vue vit à la fois : le téléphone le plus modeste n'anime jamais plus d'une eau (V5, Bacs). */
@OptIn(ExperimentalTestApi::class)
class OneLivingTankTest {
    private val focused =
        object : WindowInfo {
            override val isWindowFocused = true
        }

    @Test
    fun `seul le bac du milieu bouge, et le defilement passe la main au suivant`() =
        runDesktopComposeUiTest(width = 360, height = HEIGHT) {
            mainClock.autoAdvance = false
            setContent {
                CompositionLocalProvider(LocalWindowInfo provides focused) {
                    PiscaTheme { TanksContent(TanksUiState.Ready(emptyTanks(4))) }
                }
            }
            mainClock.advanceTimeBy(SETTLE)
            assertEquals(setOf(central()), moving())

            val before = central()
            onRoot().performTouchInput { swipeUp(startY = HEIGHT * 0.8f, endY = HEIGHT * 0.2f) }
            mainClock.advanceTimeBy(SETTLE)
            check(central() != before) { "la liste n'a pas défilé" }
            assertEquals(setOf(central()), moving())
        }

    @Test
    fun `a cote d'une fiche, la liste attend et marque le bac ouvert`() =
        runDesktopComposeUiTest(width = 360, height = HEIGHT) {
            mainClock.autoAdvance = false
            val tanks = emptyTanks(3)
            setContent {
                CompositionLocalProvider(LocalWindowInfo provides focused) {
                    PiscaTheme { TanksContent(TanksUiState.Ready(tanks), beside = tanks.first().tank.id) }
                }
            }
            mainClock.advanceTimeBy(SETTLE)
            assertEquals(emptySet(), moving())
            onNodeWithText("Bac 1", substring = true).assertIsSelected()
            onNodeWithText("Bac 2", substring = true).assert(isSelected().not())
        }

    /** Les bacs visibles, et leur place à l'écran. */
    private fun ComposeUiTest.visible(): Map<String, IntRange> =
        (1..4)
            .mapNotNull { n ->
                val name = "Bac $n"
                val node = runCatching { onNodeWithText(name, substring = true).fetchSemanticsNode() }.getOrNull() ?: return@mapNotNull null
                val bounds = node.boundsInRoot
                val rows = bounds.top.toInt().coerceAtLeast(0)..bounds.bottom.toInt().coerceAtMost(HEIGHT) - 1
                (name to rows).takeIf { bounds.height > 0 && !rows.isEmpty() }
            }.toMap()

    /** Le bac dont le milieu est le plus près de celui de la liste. */
    private fun ComposeUiTest.central(): String {
        val middle =
            onNode(hasScrollAction())
                .fetchSemanticsNode()
                .boundsInRoot.center.y
        return (1..4)
            .mapNotNull { n -> runCatching { "Bac $n" to onNodeWithText("Bac $n", substring = true).fetchSemanticsNode() }.getOrNull() }
            .minBy { (_, node) -> kotlin.math.abs(node.positionInRoot.y + node.size.height / 2 - middle) }
            .first
    }

    /** Les bacs dont l'image change en une demi-seconde. Un changement hors de tout bac, dans l'en-tête, se nomme aussi. */
    private fun ComposeUiTest.moving(): Set<String> {
        val before = onRoot().captureToImage().toPixelMap()
        mainClock.advanceTimeBy(BEAT)
        val after = onRoot().captureToImage().toPixelMap()
        val changed = (0 until before.height).filter { y -> (0 until before.width).any { x -> before[x, y] != after[x, y] } }
        val tanks = visible()
        return changed.map { y -> tanks.entries.firstOrNull { y in it.value }?.key ?: "l'en-tête" }.toSet()
    }

    private companion object {
        const val HEIGHT = 780
        const val SETTLE = 1_500L
        const val BEAT = 500L
    }
}
