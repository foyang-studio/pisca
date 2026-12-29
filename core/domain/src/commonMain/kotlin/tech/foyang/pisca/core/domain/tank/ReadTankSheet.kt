package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.model.TankId

/** La fiche d'un bac de la ferme active. */
public class ReadTankSheet(
    private val readTanks: ReadTanks,
    private val journal: HusbandryJournal,
    private val feeding: TankFeedingSettings,
    private val units: FeedingUnits,
) {
    /** `null` si le bac n'est pas, ou plus, en service dans cette ferme. */
    public suspend operator fun invoke(tankId: TankId): TankSheet? {
        val overview = readTanks().find { it.tank.id == tankId } ?: return null
        val tank = overview.tank
        val events = overview.current?.let { journal.events(tank.farmId, it.batch.id, SHOWN) }.orEmpty()
        return TankSheet(
            overview = overview,
            feeding = feeding.choices(tank.farmId, tank.id),
            events = events.filterNot { it.reversed }.asReversed(),
            unitNames = units.units(tank.farmId).associate { it.id.value to it.name },
        )
    }

    private companion object {
        /** L'appétit se lit avec son repas ; un lot en cours n'a pas de clôture qui compte. */
        val SHOWN = EntryKind.entries.toSet() - EntryKind.Appetite - EntryKind.Closure
    }
}
