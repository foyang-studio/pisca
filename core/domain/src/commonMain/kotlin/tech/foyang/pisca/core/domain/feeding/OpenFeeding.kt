package tech.foyang.pisca.core.domain.feeding

import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.stocking.FarmPacks
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.MealParameters

/** Prépare le réglage de la méthode d'un bac de la ferme active. */
public class OpenFeeding(
    private val readTanks: ReadTanks,
    private val farms: FarmRepository,
    private val settings: TankFeedingSettings,
    private val units: FeedingUnits,
    private val packs: FarmPacks,
) {
    public suspend operator fun invoke(tankId: TankId): FeedingOpening {
        val overview = readTanks().find { it.tank.id == tankId } ?: return FeedingOpening.Missing
        val farmId = overview.tank.farmId
        return meals(overview)?.let {
            FeedingOpening.Ready(FeedingDesk(overview, it, settings.choices(farmId, tankId), units.units(farmId)))
        } ?: FeedingOpening.NoModel
    }

    /** L'espèce du lot en cours (ADR-018) ; sans lot, celle de la ferme. */
    private suspend fun meals(overview: TankOverview): MealParameters? {
        val current = overview.current
        val speciesId = if (current == null) farms.farm(overview.tank.farmId)?.speciesId else current.batch.speciesId
        return speciesId?.let { packs.species(it) }?.parameters?.meals
    }
}
