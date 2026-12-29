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
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La barre se montre sur le premier écran d'une destination, et nulle part ailleurs (ADR-017). */
@OptIn(ExperimentalTestApi::class)
class DestinationBarTest {
    private val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)))
    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    private var underBar = PaddingValues()
    private var typing by mutableStateOf(false)

    private fun app(check: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent {
                PiscaTheme {
                    WithDestinationBar(stack, typing) {
                        underBar = it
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
}
