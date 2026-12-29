package tech.foyang.pisca.feature.bacs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.tank.ReadTanks

/**
 * Les bacs de la ferme. L'écran demande [refresh] chaque fois qu'il se montre : un lot mis dans un bac, un repas noté ou un
 * nouveau jour y sont alors.
 */
public class TanksViewModel(
    private val readTanks: ReadTanks,
    /** Reçoit la panne d'une lecture ratée, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow<TanksUiState>(TanksUiState.Loading)
    public val state: StateFlow<TanksUiState> = mutableState.asStateFlow()

    private var reading: Job? = null

    /** Relit tout. Ce qui était affiché le reste pendant la lecture ; une lecture plus ancienne ne passe jamais après. */
    public fun refresh() {
        reading?.cancel()
        reading =
            viewModelScope.launch {
                mutableState.value = readState(TanksUiState.Unreadable, onFailure) { TanksUiState.Ready(readTanks()) }
            }
    }
}
