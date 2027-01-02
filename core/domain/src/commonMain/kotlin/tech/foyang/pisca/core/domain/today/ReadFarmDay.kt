package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.model.FarmId

/** La journée de tous les bacs en service d'une ferme, à l'heure de la ferme. */
public class ReadFarmDay(
    private val farms: FarmRepository,
    private val tanks: TankRepository,
    private val batches: BatchRepository,
    private val units: FeedingUnits,
    private val readTank: ReadTankDay,
    private val clock: FarmClock,
) {
    /** `null` si la ferme n'existe plus. */
    public suspend operator fun invoke(farmId: FarmId): FarmDay? {
        val farm = farms.farm(farmId) ?: return null
        val now = clock.now().toLocalDateTime(TimeZone.of(farm.timeZone))
        val active = batches.batches(farmId).filter { it.closedOn == null }.associateBy { it.details.tankId }
        return FarmDay(
            farm = farm,
            readAt = now,
            tanks = tanks.tanks(farmId).map { readTank(it, active[it.id], now.date) },
            units = units.units(farmId),
            weights = UnitWeights(units.weights(farmId)),
        )
    }
}
