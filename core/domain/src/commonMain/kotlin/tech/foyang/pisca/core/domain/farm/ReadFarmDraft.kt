package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.welcome.FarmDraft

/** Les réponses enregistrées de la ferme active, prêtes à être corrigées ; `null` avant l'accueil. */
public class ReadFarmDraft(
    private val activeFarm: ActiveFarm,
    private val farms: FarmRepository,
    private val tanks: TankRepository,
) {
    public suspend operator fun invoke(): FarmDraft? =
        activeFarm.current()?.let { farms.farm(it) }?.let { farm ->
            FarmDraft(
                name = farm.name,
                countryCode = farm.countryCode,
                timeZone = farm.timeZone,
                speciesId = farm.speciesId.orEmpty(),
                cycleStarted = farm.cycleStarted == true,
                measuringBoxGrams = farm.measuringBoxGrams,
                tanks = tanks.tanks(farm.id).map { TankDraft(it.name, it.type, it.shape, it.feedingMode, it.id) },
            )
        }
}
