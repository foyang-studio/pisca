package tech.foyang.pisca.feature.bacs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.model.TankId

/** La fiche d'un bac, relue chaque fois que l'écran se montre ([refresh]). */
public class TankDetailViewModel(
    private val tankId: TankId,
    private val readSheet: ReadTankSheet,
    /** Reçoit la panne d'une lecture ratée, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow<TankDetailUiState>(TankDetailUiState.Loading)
    public val state: StateFlow<TankDetailUiState> = mutableState.asStateFlow()

    private var reading: Job? = null

    /** Relit tout. Ce qui était affiché le reste pendant la lecture ; une lecture plus ancienne ne passe jamais après. */
    public fun refresh() {
        reading?.cancel()
        reading =
            viewModelScope.launch {
                mutableState.value =
                    readState(TankDetailUiState.Unreadable, onFailure) {
                        readSheet(tankId)?.let { TankDetailUiState.Ready(it) } ?: TankDetailUiState.Missing
                    }
            }
    }
}
