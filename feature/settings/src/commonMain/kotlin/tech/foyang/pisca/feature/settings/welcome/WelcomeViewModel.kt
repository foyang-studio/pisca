package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog

/** L'accueil de configuration (E1) : le formulaire vide, avec ses réponses par défaut, qui crée la ferme. */
public class WelcomeViewModel(
    catalog: WelcomeCatalog,
    completeWelcome: CompleteWelcome,
    onSaveFailure: (Throwable) -> Unit = {},
) : FarmFormViewModel(catalog, WelcomeSource(completeWelcome), onSaveFailure) {
    /** La question suivante, ou ce qu'il faut corriger sur celle-ci. */
    public fun next(tankName: String): Unit = move { forward(it, tankName) }

    public fun back(): Unit = move { backward() }

    public fun openTank(index: Int): Unit = move { opened(index) }

    public fun newTank(name: String): Unit = move { withNewTank(name) }

    public fun removeOpenTank(): Unit = move { withoutOpenTank() }
}

internal class ViewModelWelcomeMoves(
    private val viewModel: WelcomeViewModel,
) : WelcomeMoves {
    override fun next(tankName: String) = viewModel.next(tankName)

    override fun back() = viewModel.back()

    override fun openTank(index: Int) = viewModel.openTank(index)

    override fun newTank(name: String) = viewModel.newTank(name)

    override fun removeTank() = viewModel.removeOpenTank()
}

private class WelcomeSource(
    private val completeWelcome: CompleteWelcome,
) : FarmFormSource {
    override val correcting = false

    override suspend fun read(): FarmDraft? = null

    override fun problems(draft: FarmDraft) = completeWelcome.problems(draft)

    override suspend fun save(draft: FarmDraft) = FarmFormSource.Saved(created = completeWelcome(draft).id)
}
