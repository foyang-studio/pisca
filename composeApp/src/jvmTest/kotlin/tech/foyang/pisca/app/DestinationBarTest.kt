package tech.foyang.pisca.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.screen.LocalSideInset

/** La barre se montre sur le premier écran d'une destination, et nulle part ailleurs (ADR-017). */
@OptIn(ExperimentalTestApi::class)
class DestinationBarTest {
    private val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)))
    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    private var underBar = PaddingValues()
    private var typing by mutableStateOf(false)

    private var inset = 0.dp

    private fun app(
        width: Int = 360,
        height: Int = 780,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = width, height = height) {
        setContent {
            PiscaTheme {
                WithDestinationBar(stack, typing) {
                    underBar = it
                    inset = LocalSideInset.current
                    BasicText("écran")
                }
            }
        }
        check()
    }

    private fun ComposeUiTest.bars(expected: Int) {
        waitForIdle()
        onAllNodes(tab).assertCountEquals(expected)
    }

    @Test
    fun `un onglet mene a sa destination, et la barre dit ou l'on est`() =
        app {
            onNode(tab and hasText("Aujourd’hui")).assertIsSelected()
            onNode(tab and hasText("Bacs")).performClick()
            waitForIdle()
            assertEquals(Destination.Tanks, stack.current)
            onNode(tab and hasText("Ma ferme")).performClick()
            waitForIdle()
            assertEquals(Destination.Farm, stack.current)
            onNode(tab and hasText("Ma ferme")).assertIsSelected()
        }

    @Test
    fun `la barre s'efface dans les ecrans profonds, et revient avec le retour`() =
        app {
            bars(Destination.entries.size)
            runOnIdle { stack.open(Route.FarmSettings()) }
            bars(0)
            runOnIdle { stack.back() }
            bars(Destination.entries.size)
        }

    @Test
    fun `ni l'accueil ni le refus d'une base trop recente n'ont de barre`() =
        app {
            for (root in listOf(Route.Welcome, Route.NewerData)) {
                runOnIdle { stack.resetTo(root) }
                bars(0)
            }
            runOnIdle { stack.resetTo(Route.Today) }
            bars(Destination.entries.size)
        }

    @Test
    fun `la barre s'efface devant le clavier, et rend sa place`() =
        app {
            bars(Destination.entries.size)
            runOnIdle { typing = true }
            bars(0)
            assertEquals(0.dp, underBar.calculateBottomPadding())
            runOnIdle { typing = false }
            bars(Destination.entries.size)
        }

    /** La place annoncée aux écrans va jusqu'au-dessus de la barre : rien de ce qui s'y arrête n'est dessous. */
    @Test
    fun `les ecrans recoivent la place que la barre leur cache`() =
        app {
            waitForIdle()
            val top = onNode(tab and hasText("Ma ferme")).getUnclippedBoundsInRoot().top
            assertTrue(780.dp - underBar.calculateBottomPadding() <= top)
        }

    /** La fenêtre se mesure vraiment : ce test ne donne pas la forme, il donne la taille. */
    @Test
    fun `a 600 dp la barre est a gauche, a 599 en bas`() {
        for ((width, side) in mapOf(599 to false, 600 to true)) {
            app(width, 900) {
                waitForIdle()
                val cells = Destination.entries.map { onAllNodes(tab)[it.ordinal].getUnclippedBoundsInRoot() }
                assertEquals(side, cells.map { it.left }.toSet().size == 1, "$width : empilée")
                assertEquals(!side, cells.map { it.top }.toSet().size == 1, "$width : sur une rangée")
                if (side) {
                    assertEquals(450f, (cells.first().top + cells.last().bottom).value / 2, 1f, "centrée dans la hauteur")
                    assertEquals(0.dp, underBar.calculateBottomPadding())
                    assertTrue(cells.all { it.right <= inset && it.right < (width / 2).dp }, "l'écran commence après la barre")
                } else {
                    assertEquals(0.dp, inset)
                }
            }
        }
    }

    @Test
    fun `a gauche, la barre reste dans les ecrans profonds et devant le clavier, jamais a l'accueil`() =
        app(900, 700) {
            bars(Destination.entries.size)
            runOnIdle { stack.open(Route.FarmSettings()) }
            bars(Destination.entries.size)
            runOnIdle { typing = true }
            bars(Destination.entries.size)
            for (root in listOf(Route.Welcome, Route.NewerData)) {
                runOnIdle { stack.resetTo(root) }
                bars(0)
                assertEquals(0.dp, inset)
            }
        }

    /** Un téléphone couché : tout se touche encore, quitte à défiler. */
    @Test
    fun `dans une fenetre basse, chaque destination reste atteignable`() =
        app(600, 180) {
            for (name in listOf("Ma ferme", "Aujourd’hui", "Bacs")) {
                onNode(tab and hasText(name)).performScrollTo().performClick()
                onNode(tab and hasText(name)).assertIsSelected()
            }
        }
}
