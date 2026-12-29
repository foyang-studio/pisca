package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate

/** D'où vient la quantité d'un repas : l'écran le dit (« comme hier », « à ajuster », « pas d'aliment avant la pêche »). */
public sealed interface MealBasis {
    /** Mode « Ration calculée » : la consigne. */
    public data object CalculatedRation : MealBasis

    /** « À satiété » : la quantité donnée le [on], dernier jour où ce repas a été donné, la veille le plus souvent. */
    public data class SameMeal(
        val on: LocalDate,
    ) : MealBasis

    /**
     * « À satiété », le nombre de repas a changé : une part égale du total donné le [on], dernier jour complet, « à
     * ajuster ».
     */
    public data class SharedDay(
        val on: LocalDate,
    ) : MealBasis

    /** « À satiété », sans quantité habituelle ou après une pêche : la ration calculée sert de première proposition, « à ajuster ». */
    public data object ReferenceToAdjust : MealBasis

    /** « Mon pourcentage » du poids du bac (CA-29.1). */
    public data object OwnPercentage : MealBasis

    /** « Mes quantités » : celle que l'éleveur a fixée pour ce repas (CA-29.1). */
    public data object OwnQuantity : MealBasis

    /** À zéro avant la pêche [harvest] (CA-24.1). */
    public data class Fasting(
        val harvest: PlannedHarvest,
    ) : MealBasis
}
