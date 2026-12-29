package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId

/** Les unités de mesure d'une ferme et leurs poids (CA-29.3). */
public interface FeedingUnits {
    public suspend fun add(
        farmId: FarmId,
        name: String,
    ): FeedingUnit

    public suspend fun units(farmId: FarmId): List<FeedingUnit>

    /** Enregistre le poids d'une unité ; les grammes des repas qu'il concerne se recalculent, les repas ne changent pas. */
    public suspend fun weigh(
        farmId: FarmId,
        weight: UnitWeight,
    ): PiscaId

    /** Annule un poids par un événement inverse. */
    public suspend fun reverseWeight(
        farmId: FarmId,
        weightId: PiscaId,
    )

    /** Les poids en vigueur, dans l'ordre d'enregistrement qu'attend `UnitWeights`. */
    public suspend fun weights(farmId: FarmId): List<UnitWeight>
}
