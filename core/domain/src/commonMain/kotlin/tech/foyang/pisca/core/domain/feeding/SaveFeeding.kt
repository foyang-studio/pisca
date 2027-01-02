package tech.foyang.pisca.core.domain.feeding

import tech.foyang.pisca.core.domain.tank.TankFeedingSettings

/** Enregistre la méthode et ses réglages. Les repas déjà donnés n'en dépendent pas (CA-29.1). */
public class SaveFeeding(
    private val settings: TankFeedingSettings,
) {
    public suspend operator fun invoke(
        desk: FeedingDesk,
        entry: FeedingEntry,
    ) {
        require(desk.problems(entry).isEmpty()) { "méthode à compléter" }
        val tank = desk.overview.tank
        settings.save(tank.farmId, tank.id, entry.mode, desk.choices(entry))
    }
}
