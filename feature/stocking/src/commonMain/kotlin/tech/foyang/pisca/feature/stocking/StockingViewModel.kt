package tech.foyang.pisca.feature.stocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem
import tech.foyang.pisca.core.model.TankId

/** La saisie d'un lot. Les règles et les calculs sont dans [StockingDesk] (R5) : ici, on garde les réponses. */
public class StockingViewModel(
    private val tankId: TankId,
    private val openStocking: OpenStocking,
    private val stockTank: StockTank,
    /** Reçoit la panne d'une lecture ou d'un enregistrement raté, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow(StockingUiState())
    public val state: StateFlow<StockingUiState> = mutableState.asStateFlow()

    init {
        load()
    }

    /** Relit le bac, après une lecture ratée. */
    public fun retry() {
        if (state.value.phase != StockingPhase.Unreadable) return
        mutableState.value = StockingUiState()
        load()
    }

    private fun load() {
        viewModelScope.launch {
            attempt({ _ -> mutableState.update { it.copy(phase = StockingPhase.Unreadable) } }) {
                val desk = openStocking(tankId)
                mutableState.value =
                    when {
                        desk == null -> StockingUiState(StockingPhase.Missing)
                        desk.occupied -> StockingUiState(StockingPhase.Occupied, desk)
                        else -> StockingUiState(StockingPhase.Form, desk).answering(desk, desk.blank())
                    }
            }
        }
    }

    /** [change] part toujours de la saisie la plus récente. Pendant l'enregistrement, elle ne bouge pas. */
    public fun edit(change: (StockingEntry) -> StockingEntry) {
        mutableState.update { state ->
            val desk = state.desk
            if (desk == null || state.phase != StockingPhase.Form || state.saving) state else state.answering(desk, change(state.entry))
        }
    }

    /** Enregistre, ou montre ce qu'il faut corriger. Après une panne, les réponses restent : un nouvel appel réessaie. */
    public fun submit() {
        val current = state.value
        val desk = current.desk
        if (desk == null || current.phase != StockingPhase.Form || current.saving) return
        val problems = desk.problems(current.entry)
        mutableState.update { it.copy(problems = problems, attempted = true, saving = problems.isEmpty(), saveFailed = false) }
        if (problems.isEmpty()) save(desk, current.entry)
    }

    private fun save(
        desk: StockingDesk,
        entry: StockingEntry,
    ) {
        viewModelScope.launch {
            attempt({ failure -> mutableState.update { it.copy(saving = false).after(failure) } }) {
                stockTank(desk, entry)
                mutableState.update { it.copy(phase = StockingPhase.Saved, saving = false) }
            }
        }
    }

    /** Un refus attendu a sa réponse à l'écran ; toute autre panne va au journal. */
    private fun StockingUiState.after(failure: Exception): StockingUiState =
        when ((failure as? HusbandryRefusedException)?.refusal) {
            HusbandryRefusal.TankOccupied -> copy(phase = StockingPhase.Occupied)
            HusbandryRefusal.TankArchived, HusbandryRefusal.UnknownTank -> copy(phase = StockingPhase.Missing)
            HusbandryRefusal.InTheFuture -> copy(problems = listOf(StockingProblem.DateInFuture))
            else -> copy(saveFailed = true)
        }

    /** Toute panne du stockage est rattrapée : ses types vivent dans `core:data`, que ce module ne voit pas. */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun attempt(
        failed: (Exception) -> Unit,
        block: suspend () -> Unit,
    ) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (refused: HusbandryRefusedException) {
            failed(refused)
        } catch (failure: Exception) {
            onFailure(failure)
            failed(failure)
        }
    }
}

private fun StockingUiState.answering(
    desk: StockingDesk,
    entry: StockingEntry,
): StockingUiState =
    copy(entry = entry, preview = desk.preview(entry), problems = if (attempted) desk.problems(entry) else emptyList(), saveFailed = false)
