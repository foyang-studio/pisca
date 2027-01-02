package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository

/** Les bacs en service de la ferme active, dans l'ordre de leur création, chacun avec son lot en cours. */
public class ReadTanks(
    private val activeFarm: ActiveFarm,
    private val farms: FarmRepository,
    private val tanks: TankRepository,
    private val currentBatches: ReadCurrentBatches,
) {
    public suspend operator fun invoke(): List<TankOverview> {
        val farm = activeFarm.current()?.let { farms.farm(it) } ?: return emptyList()
        val current = currentBatches(farm)
        return tanks.tanks(farm.id).map { TankOverview(it, current[it.id]) }
    }
}
