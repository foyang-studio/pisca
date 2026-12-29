package tech.foyang.pisca.core.domain.stocking

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId

/** Prépare la mise d'un lot dans un bac de la ferme active. */
public class OpenStocking(
    private val activeFarm: ActiveFarm,
    private val farms: FarmRepository,
    private val tanks: TankRepository,
    private val batches: BatchRepository,
    private val packs: FarmPacks,
    private val clock: FarmClock,
) {
    /** `null` si le bac n'est pas, ou plus, en service dans cette ferme. */
    public suspend operator fun invoke(tankId: TankId): StockingDesk? {
        val farm = activeFarm.current()?.let { farms.farm(it) }
        return farm?.let { tanks.tanks(it.id).find { tank -> tank.id == tankId } }?.let { tank -> desk(farm, tank) }
    }

    private suspend fun desk(
        farm: Farm,
        tank: Tank,
    ): StockingDesk =
        StockingDesk(
            tank = tank,
            today = clock.now().toLocalDateTime(TimeZone.of(farm.timeZone)).date,
            currency = checkNotNull(packs.currency(farm.countryCode)) { "pays sans pack : ${farm.countryCode}" },
            species = farm.speciesId?.let { packs.species(it) },
            underWay = farm.cycleStarted == true,
            occupied = batches.batches(farm.id).any { it.details.tankId == tank.id && it.closedOn == null },
        )
}
