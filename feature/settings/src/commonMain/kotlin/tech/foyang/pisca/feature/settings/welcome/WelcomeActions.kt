package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft

/** Ce que l'accueil demande au ViewModel, ou à la navigation. Une preview n'en fait rien. */
internal interface WelcomeActions {
    fun farmName(name: String) {}

    fun country(code: String) {}

    fun species(id: String) {}

    fun cycleStarted(started: Boolean) {}

    fun measuringBox(grams: Int?) {}

    fun addTank(tank: TankDraft) {}

    fun changeTank(
        index: Int,
        tank: TankDraft,
    ) {}

    fun removeTank(index: Int) {}

    fun submit() {}

    fun search() {}

    fun help() {}
}

/** Les réponses vont au ViewModel, la recherche et l'aide à la navigation de l'app. */
internal class ViewModelWelcomeActions(
    private val viewModel: WelcomeViewModel,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : WelcomeActions {
    override fun farmName(name: String) = viewModel.setFarmName(name)

    override fun country(code: String) = viewModel.selectCountry(code)

    override fun species(id: String) = viewModel.selectSpecies(id)

    override fun cycleStarted(started: Boolean) = viewModel.setCycleStarted(started)

    override fun measuringBox(grams: Int?) = viewModel.setMeasuringBox(grams)

    override fun addTank(tank: TankDraft) = viewModel.addTank(tank)

    override fun changeTank(
        index: Int,
        tank: TankDraft,
    ) = viewModel.replaceTank(index, tank)

    override fun removeTank(index: Int) = viewModel.removeTank(index)

    override fun submit() = viewModel.submit()

    override fun search() = onSearch()

    override fun help() = onHelp()
}
