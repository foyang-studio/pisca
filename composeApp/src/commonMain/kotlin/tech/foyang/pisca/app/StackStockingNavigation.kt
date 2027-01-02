package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.feature.stocking.StockingNavigation

/** L'écran d'un lot, [route], sur la pile de l'app. */
internal class StackStockingNavigation(
    private val stack: RouteStack,
    private val route: Route.Stocking,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : StockingNavigation {
    override fun back() = stack.back()

    override fun search() = onSearch()

    override fun help() = onHelp()

    override val leaving: Boolean get() = stack.leaving != null && stack.top == route

    override fun hold(unsaved: Boolean) = stack.hold(route, unsaved)

    override fun stay() = stack.stay()

    override fun quit() = stack.quit()
}
