package tech.foyang.pisca.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.screen.WindowFold
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Sur un grand écran, la liste des bacs et une fiche sont côte à côte, et plier l'appareil ne perd rien. */
@OptIn(ExperimentalTestApi::class)
class TankPanesTest {
    private val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)), Destination.Tanks)
    private val first = TankId.new()
    private val second = TankId.new()
    private val noted = mutableStateOf<String?>(first.value)
    private var panes by mutableStateOf(TankPanes(beside = true, first = noted))
    private val system = NavigationEventDispatcher(OnBackCompletedFallback { })
    private val button = DirectNavigationEventInput().also(system::addInput)

    @Test
    fun `sans choix, la fiche du premier bac est a cote, hors de la pile`() =
        display {
            sees("liste 0", "fiche 1 0")
            assertEquals(listOf<Route>(Route.Tanks), stack.routes)
            assertTrue(panes.together(stack))
        }

    @Test
    fun `choisir un bac change la fiche, et la liste ne bouge pas`() =
        display {
            tap("liste 0")
            choose(second)
            sees("liste 1", "fiche 2 0")
            choose(first)
            sees("liste 1", "fiche 1 0")
            assertEquals(listOf(Route.Tanks, Route.TankDetail(first)), stack.routes)
        }

    /** Un bac touché dans Ma ferme, pendant la saisie d'un lot : la question d'abord, et rien par-dessus elle. */
    @Test
    fun `choisir un bac ailleurs ne cache pas une saisie en attente`() {
        val stocking = Route.Stocking(first)
        stack.open(Route.TankDetail(first))
        stack.open(stocking)
        stack.hold(stocking, unsaved = true)
        stack.select(Destination.Farm)
        panes.choose(stack, second)
        assertEquals(stocking, stack.top)
        assertEquals(RouteStack.Leaving(Route.Tanks), stack.leaving)
    }

    @Test
    fun `plier garde la fiche choisie et ce qu'on y a fait, deplier aussi`() =
        display {
            tap("liste 0")
            choose(second)
            tap("fiche 2 0")
            runOnIdle { panes = TankPanes(beside = false, first = noted) }
            sees("fiche 2 1")
            runOnIdle { panes = TankPanes(beside = true, first = noted) }
            sees("liste 1", "fiche 2 1")
        }

    @Test
    fun `plier sans avoir choisi montre la liste`() =
        display {
            tap("liste 0")
            sees("liste 1", "fiche 1 0")
            runOnIdle { panes = TankPanes(beside = false, first = noted) }
            sees("liste 1")
        }

    /** Les deux sont à l'écran : un retour qui ne fermerait que la fiche ne montrerait que celle d'un autre bac. */
    @Test
    fun `le retour quitte la liste et la fiche ensemble, et le choix reste`() =
        display {
            choose(second)
            sees("liste 0", "fiche 2 0")
            runOnIdle { button.backCompleted() }
            sees("Aujourd’hui 0")
            runOnIdle { stack.select(Destination.Tanks) }
            sees("liste 0", "fiche 2 0")
        }

    /** La recherche est restée ouverte entre les deux : le retour y mène, il ne quitte pas Bacs. */
    @Test
    fun `avec un ecran entre la liste et la fiche, le retour ne ferme que la fiche`() =
        display {
            runOnIdle {
                stack.open(Route.Search)
                stack.open(Route.TankDetail(second))
            }
            sees("liste 0", "fiche 2 0")
            assertEquals(false, panes.together(stack))
            runOnIdle { button.backCompleted() }
            sees("autre 0")
        }

    @Test
    fun `un autre ecran ouvert dans Bacs prend toute la place, et le retour les retrouve`() =
        display {
            runOnIdle { stack.open(Route.Search) }
            sees("autre 0")
            runOnIdle { button.backCompleted() }
            sees("liste 0", "fiche 1 0")
        }

    @Test
    fun `sans bac, la liste est seule`() {
        noted.value = null
        display { sees("liste 0") }
    }

    @Test
    fun `sur une pliure, la liste s'arrete avant et la fiche commence apres`() {
        panes = TankPanes(beside = true, WindowFold(IntRect(420, 0, 440, 768), vertical = true), noted)
        display {
            sees("liste 0", "fiche 1 0")
            assertTrue(onNodeWithText("liste 0").getUnclippedBoundsInRoot().right <= 420.dp)
            assertTrue(onNodeWithText("fiche 1 0").getUnclippedBoundsInRoot().left >= 440.dp)
        }
    }

    private fun ComposeUiTest.choose(tank: TankId) = runOnIdle { panes.choose(stack, tank) }

    private fun ComposeUiTest.tap(text: String) {
        waitForIdle()
        onNodeWithText(text).performClick()
    }

    /** Ces écrans, et aucun autre. */
    private fun ComposeUiTest.sees(vararg texts: String) {
        waitForIdle()
        for (text in texts) onNodeWithText(text).assertExists("absent : $text")
        assertEquals(texts.size, onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
    }

    /** Un écran dit son nom et combien de fois on l'a touché ; [runDesktopComposeUiTest] fait 1024 x 768. */
    private fun display(check: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest {
            val owner =
                object : ViewModelStoreOwner {
                    override val viewModelStore = ViewModelStore()
                }
            val phone =
                object : NavigationEventDispatcherOwner {
                    override val navigationEventDispatcher = system
                }
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides owner, LocalNavigationEventDispatcherOwner provides phone) {
                    StackDisplay(stack, panes) { route ->
                        var touches by rememberSaveable { mutableIntStateOf(0) }
                        BasicText("${nameOf(route)} $touches", Modifier.clickable { touches++ })
                    }
                }
            }
            check()
        }

    private fun nameOf(route: Route): String =
        when (route) {
            Route.Today -> "Aujourd’hui"
            Route.Tanks -> "liste"
            Route.TankDetail(first) -> "fiche 1"
            Route.TankDetail(second) -> "fiche 2"
            else -> "autre"
        }
}
