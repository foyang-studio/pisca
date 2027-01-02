package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.DayPlan
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.ReadDayPlan
import tech.foyang.pisca.core.domain.stocking.FarmPacks
import tech.foyang.pisca.core.domain.stocking.SpeciesModel
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadTankFeeding
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.model.Tank

/** La journée d'un bac, avec le modèle de l'espèce de son lot, et non celui de la ferme (ADR-018). */
public class ReadTankDay(
    private val journal: HusbandryJournal,
    private val settings: TankFeedingSettings,
    private val packs: FarmPacks,
) {
    /** [batch] est le lot en cours du bac, `null` s'il n'en a pas. */
    public suspend operator fun invoke(
        tank: Tank,
        batch: Batch?,
        today: LocalDate,
    ): TankDay {
        if (batch == null) return TankDay.Empty(tank)
        val species = batch.speciesId?.let { packs.species(it) }
        return if (species == null) {
            TankDay.UnknownSpecies(tank, batch)
        } else {
            TankDay.Stocked(tank, species, plan(tank, batch, species, today), proposed(tank, species))
        }
    }

    private suspend fun proposed(
        tank: Tank,
        species: SpeciesModel,
    ): Boolean {
        val untouched = settings.choices(tank.farmId, tank.id) == FeedingChoices()
        return untouched && tank.feedingMode == species.parameters.meals.defaultMode.value
    }

    private suspend fun plan(
        tank: Tank,
        batch: Batch,
        species: SpeciesModel,
        today: LocalDate,
    ): DayPlan = ReadDayPlan(journal, ReadTankFeeding(settings, species.parameters.meals), species.parameters)(tank, batch, today)
}
