package tech.foyang.pisca.core.domain.welcome

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.tank.TankRepository

/**
 * La porte de l'app (CA-01.5) : l'accueil tant qu'il n'y a ni ferme active ni bac ; jamais l'accueil
 * pendant la lecture du stockage.
 */
public class ResolveStart(
    activeFarm: ActiveFarm,
    tanks: TankRepository,
) {
    public val destination: Flow<StartDestination> =
        activeFarm.state.map { state ->
            when (state) {
                ActiveFarmState.Loading -> {
                    StartDestination.Loading
                }

                ActiveFarmState.None -> {
                    StartDestination.Welcome
                }

                is ActiveFarmState.Selected -> {
                    if (tanks.tanks(state.farmId).isEmpty()) StartDestination.Welcome else StartDestination.Today(state.farmId)
                }
            }
        }
}
