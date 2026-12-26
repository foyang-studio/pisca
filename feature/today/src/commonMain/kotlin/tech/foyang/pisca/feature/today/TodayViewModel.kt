package tech.foyang.pisca.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.tank.TankRepository

/** Lit la ferme active et ses bacs, relus à chaque changement de ferme active. Rien ne les modifie ailleurs en M1. */
public class TodayViewModel(
    activeFarm: ActiveFarm,
    farms: FarmRepository,
    tanks: TankRepository,
) : ViewModel() {
    public val state: StateFlow<TodayUiState> =
        activeFarm.state
            .map { active ->
                if (active is ActiveFarmState.Selected) {
                    TodayUiState(loaded = true, farmName = farms.farm(active.farmId)?.name, tanks = tanks.tanks(active.farmId))
                } else {
                    TodayUiState()
                }
            }.stateIn(viewModelScope, SharingStarted.Eagerly, TodayUiState())
}
