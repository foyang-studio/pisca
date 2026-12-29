package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode

/** Les réglages d'alimentation des bacs (US-29). Ils se changent à tout moment ; les repas donnés n'en dépendent pas. */
public interface TankFeedingSettings {
    /** Ce que l'éleveur a réglé pour ce bac ; les valeurs proposées s'il n'a rien réglé. */
    public suspend fun choices(
        farmId: FarmId,
        tankId: TankId,
    ): FeedingChoices

    /**
     * Enregistre la méthode et ses réglages ensemble.
     *
     * @throws tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException si le bac ou une unité n'est pas de cette
     *   ferme, ou si la méthode n'a pas ce qu'il lui faut ; rien n'est alors écrit.
     */
    public suspend fun save(
        farmId: FarmId,
        tankId: TankId,
        mode: FeedingMode,
        choices: FeedingChoices,
    )
}
