package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.form.FormNavigation

/** Un écran de saisie, [route], sur la pile de l'app. */
internal class StackFormNavigation(
    private val stack: RouteStack,
    private val route: Route,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : FormNavigation {
    override fun back() = stack.back()

    override fun search() = onSearch()

    override fun help() = onHelp()

    override val leaving: Boolean get() = stack.leaving != null && stack.top == route

    override fun hold(unsaved: Boolean) = stack.hold(route, unsaved)

    override fun stay() = stack.stay()

    override fun quit() = stack.quit()
}
