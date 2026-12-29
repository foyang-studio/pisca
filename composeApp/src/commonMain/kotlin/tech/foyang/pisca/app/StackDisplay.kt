package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import tech.foyang.pisca.core.model.Route

/**
 * L'écran courant de [stack]. Chaque destination a ses propres entrées, même cachée : ses écrans gardent leur saisie, leur
 * défilement et leurs ViewModels jusqu'à ce qu'on les ferme vraiment.
 */
@Composable
internal fun StackDisplay(
    stack: RouteStack,
    screen: @Composable (Route) -> Unit,
) {
    val entries =
        Destination.entries.associateWith { destination ->
            key(destination) {
                rememberDecoratedNavEntries(
                    backStack = stack.routesOf(destination),
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberEntryViewModels(stack)),
                    entryProvider = { route -> NavEntry(route, contentKey = destination.entryKey(route)) { screen(it) } },
                )
            }
        }
    NavDisplay(entries = stack.shown.flatMap(entries::getValue), onBack = stack::back)
}
