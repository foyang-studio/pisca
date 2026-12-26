package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.domain.engine.meal.TankFeeding
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.species.MealParameters

/** L'alimentation d'un bac telle que l'attend le plan de repas : sa méthode, ses réglages, sinon ceux du pack. */
public class ReadTankFeeding(
    private val settings: TankFeedingSettings,
    private val meals: MealParameters,
) {
    public suspend operator fun invoke(tank: Tank): TankFeeding = settings.choices(tank.farmId, tank.id).feeding(tank.feedingMode, meals)
}
