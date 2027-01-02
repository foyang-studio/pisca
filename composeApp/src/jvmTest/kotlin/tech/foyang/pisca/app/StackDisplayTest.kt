package tech.foyang.pisca.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import kotlin.test.Test
import kotlin.test.assertEquals

/** Un écran caché par une autre destination garde ce qu'on y a fait ; un écran fermé repart de zéro. */
@OptIn(ExperimentalTestApi::class)
class StackDisplayTest {
    private val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)))
    private val owner =
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }

    @Test
    fun `une destination cachee garde l'etat et les ViewModels de ses ecrans`() =
        display {
            tap("today 0 0")
            sees("today 1 1")
            runOnIdle { stack.select(Destination.Farm) }
            tap("settings 0 0")
            runOnIdle { stack.select(Destination.Today) }
            sees("today 1 1")
            runOnIdle { stack.select(Destination.Farm) }
            sees("settings 1 1")
        }

    @Test
    fun `un ecran ferme repart de zero, meme si l'autre destination a le sien`() =
        display {
            runOnIdle { stack.open(Route.Search) }
            tap("search 0 0")
            runOnIdle {
                stack.select(Destination.Farm)
                stack.open(Route.Search)
            }
            tap("search 0 0")
            tap("search 1 1")
            runOnIdle { stack.back() }
            sees("settings 0 0")
            runOnIdle { stack.open(Route.Search) }
            sees("search 0 0")
            runOnIdle { stack.select(Destination.Today) }
            sees("search 1 1")
        }

    @Test
    fun `une saisie commencee pour un bac ne ressort jamais pour un autre`() =
        display {
            val (first, second) = List(2) { Route.Stocking(TankId.new()) }
            runOnIdle { stack.open(first) }
            tap("${first.screenKey()} 0 0")
            runOnIdle { stack.open(second) }
            sees("${second.screenKey()} 0 0")
            runOnIdle { stack.back() }
            sees("${first.screenKey()} 1 1")
        }

    /** Le retour du système : sans écran où revenir, NavDisplay le lui laisse, et l'app se quitte. */
    @Test
    fun `le retour ne quitte pas l'app tant qu'une saisie est retenue ailleurs`() {
        var left = 0
        val system = NavigationEventDispatcher(OnBackCompletedFallback { left++ })
        val button = DirectNavigationEventInput().also(system::addInput)
        val phone =
            object : NavigationEventDispatcherOwner {
                override val navigationEventDispatcher = system
            }
        runDesktopComposeUiTest {
            setContent { CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides phone) { Screens() } }
            runOnIdle {
                stack.select(Destination.Farm)
                stack.hold(Route.Settings, unsaved = true)
                stack.select(Destination.Today)
            }
            sees("today 0 0")
            runOnIdle { button.backCompleted() }
            sees("settings 0 0")
            assertEquals(0, left, "l'app s'est quittée sur une saisie")

            runOnIdle {
                stack.hold(Route.Settings, unsaved = false)
                stack.select(Destination.Today)
            }
            sees("today 0 0")
            runOnIdle { button.backCompleted() }
            waitForIdle()
            assertEquals(1, left, "sans saisie, le retour quitte l'app")
        }
    }

    @Test
    fun `une destination cachee pendant la recreation garde son etat`() =
        runDesktopComposeUiTest {
            // Ce que fait Android : tout est enregistré, l'affichage est détruit, puis refait à partir de l'enregistrement.
            var registry by mutableStateOf<SaveableStateRegistry?>(SaveableStateRegistry(restoredValues = null) { true })
            setContent {
                registry?.let { CompositionLocalProvider(LocalSaveableStateRegistry provides it) { Screens() } }
            }
            tap("today 0 0")
            runOnIdle { stack.select(Destination.Farm) }
            sees("settings 0 0")
            val saved = runOnIdle { registry?.performSave().also { registry = null } }
            waitForIdle()
            runOnIdle { registry = SaveableStateRegistry(saved) { true } }
            sees("settings 0 0")
            runOnIdle { stack.back() }
            sees("today 1 1")
        }

    private fun display(check: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest {
            setContent { Screens() }
            check()
        }

    /** Un écran dit son nom, combien de fois on l'a touché selon son état enregistré, puis selon son ViewModel. */
    @Composable
    private fun Screens() =
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
            StackDisplay(stack) { route ->
                var saved by rememberSaveable { mutableIntStateOf(0) }
                val touches = viewModel { Touches() }
                BasicText(
                    "${route.screenKey()} $saved ${touches.count}",
                    Modifier.clickable {
                        saved++
                        touches.count++
                    },
                )
            }
        }

    private class Touches : ViewModel() {
        var count by mutableIntStateOf(0)
    }

    private fun ComposeUiTest.tap(text: String) {
        waitForIdle()
        onNodeWithText(text).performClick()
    }

    private fun ComposeUiTest.sees(text: String) {
        waitForIdle()
        onNodeWithText(text).assertExists()
    }
}
