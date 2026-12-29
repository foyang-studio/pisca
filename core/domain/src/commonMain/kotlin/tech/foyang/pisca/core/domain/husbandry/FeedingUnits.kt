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

    /** @throws HusbandryRefusedException si l'unité n'est pas de cette ferme. */
    public suspend fun rename(
        farmId: FarmId,
        unitId: PiscaId,
        name: String,
    )

    /**
     * « J'ai une boîte de mesure » : l'unité de l'accueil, créée au besoin. Son poids est facultatif ; sans lui, les repas
     * s'enregistrent en nombre de boîtes et leurs grammes attendent (CA-29.3).
     */
    public suspend fun useMeasuringBox(farmId: FarmId): FeedingUnit

    /** @throws HusbandryRefusedException si l'unité n'est pas de cette ferme. */
    public suspend fun setInUse(
        farmId: FarmId,
        unitId: PiscaId,
        inUse: Boolean,
    )

    /** Les unités, la boîte de l'accueil comprise ; une ferme enregistrée avant les unités reçoit la sienne ici. */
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
