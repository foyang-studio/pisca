package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.feature.settings.farm.FarmSettingsNavigation

/** La rubrique Ferme sur la pile de l'app. */
internal class StackFarmNavigation(
    private val stack: RouteStack,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : FarmSettingsNavigation {
    override fun back() = stack.back()

    override fun search() = onSearch()

    override fun help() = onHelp()

    override val leaving: Boolean get() = stack.leaving != null && stack.top is Route.FarmSettings

    override fun hold(unsaved: Boolean) = stack.hold(Route.FarmSettings(), unsaved)

    override fun stay() = stack.stay()

    override fun quit() = stack.quit()
}
