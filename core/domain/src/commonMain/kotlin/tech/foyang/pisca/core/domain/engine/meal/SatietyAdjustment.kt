package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.model.species.MealParameters
import kotlin.math.roundToLong

/** La correction de la quantité proposée, par pas d'une demi-boîte, jamais sous zéro (CA-20b.3). */
public class SatietyAdjustment(
    private val parameters: MealParameters,
) {
    /** [grams] corrigés de [steps] pas (négatif pour moins), avec une boîte de [boxG] grammes. */
    public fun adjust(
        grams: Long,
        boxG: Double,
        steps: Int,
    ): Long {
        require(grams >= 0 && boxG > 0) { "quantité positive ou nulle et boîte positive attendues" }
        return (grams + steps * parameters.adjustStepBoxes.value.toDouble() * boxG).roundToLong().coerceAtLeast(0)
    }

    /** [units] corrigées de [steps] demi-unités, quand le poids de l'unité n'est pas connu (CA-29.3). */
    public fun adjust(
        units: FeedQuantity.Units,
        steps: Int,
    ): FeedQuantity.Units = units.copy(halfUnits = (units.halfUnits + steps).coerceAtLeast(0))
}
