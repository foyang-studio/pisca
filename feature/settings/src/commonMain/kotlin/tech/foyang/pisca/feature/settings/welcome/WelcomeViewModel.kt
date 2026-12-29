package tech.foyang.pisca.feature.settings.welcome

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress

/** L'accueil de configuration (E1) : le formulaire vide, avec ses réponses par défaut, qui crée la ferme. */
public class WelcomeViewModel(
    catalog: WelcomeCatalog,
    completeWelcome: CompleteWelcome,
    memory: WelcomeMemory,
    onSaveFailure: (Throwable) -> Unit = {},
) : FarmFormViewModel(catalog, WelcomeSource(completeWelcome, memory), onSaveFailure) {
    init {
        // Chaque réponse part au stockage dès qu'elle change, une écriture à la fois. Pendant et après la création, plus rien.
        viewModelScope.launch {
            var kept: WelcomeProgress? = null
            state.takeWhile { it.completed == null }.filter { it.loaded }.collect {
                val progress = it.progress()
                if (progress != kept && !state.value.saving) {
                    memory.keep(progress)
                    kept = progress
                }
            }
        }
    }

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
    private val memory: WelcomeMemory,
) : FarmFormSource {
    override val correcting = false

    override suspend fun read(): FarmDraft? = null

    override suspend fun resume() = memory.read()

    override fun problems(draft: FarmDraft) = completeWelcome.problems(draft)

    override suspend fun save(draft: FarmDraft): FarmFormSource.Saved {
        val farm = completeWelcome(draft)
        // La porte ouvre Aujourd'hui dès que la ferme existe, et ferme cet écran : l'oubli va quand même au bout.
        withContext(NonCancellable) { memory.forget() }
        return FarmFormSource.Saved(created = farm.id)
    }
}
