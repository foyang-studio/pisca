package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.meal.PlannedMeal

/**
 * Un repas du jour, prévu et peut-être donné.
 *
 * @property fed ce qui a été enregistré : « Nourri ✓ », avec l'heure du geste ; `null` tant que le repas reste à donner.
 * @property appetite le dernier appétit noté pour ce repas (CA-22.1).
 */
public data class DayMeal(
    val slot: MealSlot,
    val planned: PlannedMeal,
    val fed: HusbandryEvent? = null,
    val appetite: Appetite? = null,
)
