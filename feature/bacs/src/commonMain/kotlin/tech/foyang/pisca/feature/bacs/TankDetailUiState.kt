package tech.foyang.pisca.feature.bacs

import tech.foyang.pisca.core.domain.tank.TankSheet

/** Ce que montre la fiche d'un bac. */
public sealed interface TankDetailUiState {
    public data object Loading : TankDetailUiState

    public data object Unreadable : TankDetailUiState

    /** Le bac a été retiré ou archivé depuis que sa fiche est ouverte. */
    public data object Missing : TankDetailUiState

    public data class Ready(
        val sheet: TankSheet,
    ) : TankDetailUiState
}
