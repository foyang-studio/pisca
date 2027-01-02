package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import tech.foyang.pisca.core.model.Route

/**
 * L'écran courant de [stack]. Chaque destination a ses propres entrées, même cachée : ses écrans gardent leur saisie, leur
 * défilement et leurs ViewModels jusqu'à ce qu'on les ferme vraiment. Sur un grand écran, [panes] met la liste des bacs et
 * une fiche côte à côte : ce sont les mêmes écrans, et plier l'appareil ne leur fait rien perdre.
 */
@Composable
internal fun StackDisplay(
    stack: RouteStack,
    panes: TankPanes = remember { TankPanes(beside = false) },
    screen: @Composable (Route) -> Unit,
) {
    val entries =
        Destination.entries.associateWith { destination ->
            key(destination) {
                rememberDecoratedNavEntries(
                    backStack = panes.routesOf(stack, destination),
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberEntryViewModels(stack)),
                    entryProvider = { route ->
                        val metadata = if (route is Route.TankDetail) mapOf<String, Any>(TANK_SHEET to true) else emptyMap()
                        NavEntry(route, contentKey = destination.entryKey(route), metadata = metadata) { screen(it) }
                    },
                )
            }
        }
    NavDisplay(
        entries = stack.shown.flatMap(entries::getValue),
        sceneStrategies = remember(panes) { listOf(tankPanesStrategy(panes)) },
        // La liste et la fiche sont à l'écran ensemble : on les quitte ensemble.
        onBack = { if (panes.showsTanks(stack) && panes.together(stack)) stack.select(Destination.Today) else stack.back() },
    )
}
