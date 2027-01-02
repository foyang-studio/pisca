package tech.foyang.pisca.feature.bacs.feeding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingOpening
import tech.foyang.pisca.core.domain.feeding.OpenFeeding
import tech.foyang.pisca.core.domain.feeding.SaveFeeding
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode

/** La méthode d'un bac. Les règles sont dans [FeedingDesk] (R5) : ici, on garde les réponses. */
public class FeedingViewModel(
    private val tankId: TankId,
    private val openFeeding: OpenFeeding,
    private val saveFeeding: SaveFeeding,
    /** Reçoit la panne d'une lecture ou d'un enregistrement raté, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel(),
    FeedingActions {
    private val mutableState = MutableStateFlow(FeedingUiState())
    public val state: StateFlow<FeedingUiState> = mutableState.asStateFlow()

    init {
        load()
    }

    override fun retry() {
        if (state.value.phase != FeedingPhase.Unreadable) return
        mutableState.value = FeedingUiState()
        load()
    }

    private fun load() {
        viewModelScope.launch {
            attempt({ mutableState.value = FeedingUiState(FeedingPhase.Unreadable) }) {
                mutableState.value =
                    when (val opening = openFeeding(tankId)) {
                        FeedingOpening.Missing -> FeedingUiState(FeedingPhase.Missing)
                        FeedingOpening.NoModel -> FeedingUiState(FeedingPhase.NoModel)
                        is FeedingOpening.Ready -> FeedingUiState(FeedingPhase.Form, opening.desk, opening.desk.start)
                    }
            }
        }
    }

    /** Pendant l'enregistrement, les réponses ne bougent pas. */
    private fun change(change: FeedingUiState.(FeedingDesk) -> FeedingUiState) {
        mutableState.update { state ->
            val desk = state.desk
            if (desk == null || state.phase != FeedingPhase.Form || state.saving) state else state.change(desk).checked(desk)
        }
    }

    private fun FeedingUiState.checked(desk: FeedingDesk) =
        copy(problems = if (attempted) desk.problems(entry) else emptySet(), saveFailed = false)

    override fun edit(change: (FeedingEntry) -> FeedingEntry): Unit = change { copy(entry = change(entry)) }

    override fun choose(mode: FeedingMode): Unit = change { desk -> copy(entry = desk.choose(entry, mode), answers = null) }

    override fun ask(answers: List<Boolean>): Unit = change { copy(answers = answers) }

    override fun submit() {
        val current = state.value
        val desk = current.desk
        if (desk == null || current.phase != FeedingPhase.Form || current.saving) return
        val problems = desk.problems(current.entry)
        mutableState.update { it.copy(problems = problems, attempted = true, saving = problems.isEmpty(), saveFailed = false) }
        if (problems.isEmpty()) save(desk, current.entry)
    }

    private fun save(
        desk: FeedingDesk,
        entry: FeedingEntry,
    ) {
        viewModelScope.launch {
            attempt({ refusal -> mutableState.update { it.copy(saving = false).after(refusal) } }) {
                saveFeeding(desk, entry)
                mutableState.update { it.copy(phase = FeedingPhase.Saved, saving = false) }
            }
        }
    }

    private fun FeedingUiState.after(refusal: HusbandryRefusal?): FeedingUiState =
        when (refusal) {
            HusbandryRefusal.TankArchived, HusbandryRefusal.UnknownTank -> copy(phase = FeedingPhase.Missing)
            else -> copy(saveFailed = true)
        }

    /** Un refus attendu a sa réponse à l'écran ; toute autre panne va au journal, ses types vivent dans `core:data`. */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun attempt(
        failed: (HusbandryRefusal?) -> Unit,
        block: suspend () -> Unit,
    ) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (refused: HusbandryRefusedException) {
            failed(refused.refusal)
        } catch (failure: Exception) {
            onFailure(failure)
            failed(null)
        }
    }
}
