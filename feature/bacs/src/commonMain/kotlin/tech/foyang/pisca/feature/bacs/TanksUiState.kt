package tech.foyang.pisca.feature.bacs

import tech.foyang.pisca.core.domain.tank.TankOverview

/** Ce que montre la liste des bacs. */
public sealed interface TanksUiState {
    public data object Loading : TanksUiState

    public data object Unreadable : TanksUiState

    public data class Ready(
        val tanks: List<TankOverview>,
    ) : TanksUiState
}
