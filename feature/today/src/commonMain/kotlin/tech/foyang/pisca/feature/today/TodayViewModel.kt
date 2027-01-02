package tech.foyang.pisca.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.currentBatches
import tech.foyang.pisca.core.domain.tank.TankRepository

/** La ferme active et ses bacs, relus dès qu'une correction les change (ENF-8.4). Leurs lots se relisent à chaque retour. */
@OptIn(ExperimentalCoroutinesApi::class)
public class TodayViewModel(
    activeFarm: ActiveFarm,
    farms: FarmRepository,
    tanks: TankRepository,
    batches: BatchRepository,
) : ViewModel() {
    private val returns = MutableStateFlow(0)

    public val state: StateFlow<TodayUiState> =
        activeFarm.state
            .flatMapLatest { active ->
                if (active is ActiveFarmState.Selected) {
                    combine(farms.observe(active.farmId), tanks.observe(active.farmId), returns) { farm, all, _ ->
                        val stocked = batches.currentBatches(active.farmId).map { it.details.tankId }.toSet()
                        TodayUiState(loaded = true, farmName = farm?.name, tanks = all, stocked = stocked)
                    }
                } else {
                    flowOf(TodayUiState())
                }
            }.stateIn(viewModelScope, SharingStarted.Eagerly, TodayUiState())

    /** L'écran revient : un lot a pu être mis dans un bac, ou clôturé. */
    public fun refresh() {
        returns.update { it + 1 }
    }
}
