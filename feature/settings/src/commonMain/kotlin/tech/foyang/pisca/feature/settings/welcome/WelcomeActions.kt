package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft

/** Ce que le formulaire de la ferme demande au ViewModel, ou à la navigation. Une preview n'en fait rien. */
internal interface WelcomeActions {
    fun farmName(name: String) {}

    fun country(code: String) {}

    fun answerCountry(accepted: Boolean) {}

    fun species(id: String) {}

    fun cycleStarted(started: Boolean) {}

    fun measuringBox(grams: Int?) {}

    fun changeTanks(change: (List<TankDraft>) -> List<TankDraft>) {}

    fun submit() {}

    fun search() {}

    fun help() {}
}

/** Ce qui change d'écran dans l'accueil. Une preview n'en fait rien. */
internal interface WelcomeMoves {
    /** Vers la suite ; le premier bac s'appelle [tankName] tant qu'on ne le renomme pas. */
    fun next(tankName: String) {}

    fun back() {}

    fun openTank(index: Int) {}

    fun newTank(name: String) {}

    fun removeTank() {}
}

/** Les réponses vont au ViewModel, la recherche et l'aide à la navigation de l'app. */
internal class ViewModelWelcomeActions(
    private val viewModel: FarmFormViewModel,
    private val onSearch: () -> Unit,
    private val onHelp: () -> Unit,
) : WelcomeActions {
    override fun farmName(name: String) = viewModel.setFarmName(name)

    override fun country(code: String) = viewModel.selectCountry(code)

    override fun answerCountry(accepted: Boolean) = viewModel.answerCountry(accepted)

    override fun species(id: String) = viewModel.selectSpecies(id)

    override fun cycleStarted(started: Boolean) = viewModel.setCycleStarted(started)

    override fun measuringBox(grams: Int?) = viewModel.setMeasuringBox(grams)

    override fun changeTanks(change: (List<TankDraft>) -> List<TankDraft>) = viewModel.changeTanks(change)

    override fun submit() = viewModel.submit()

    override fun search() = onSearch()

    override fun help() = onHelp()
}
