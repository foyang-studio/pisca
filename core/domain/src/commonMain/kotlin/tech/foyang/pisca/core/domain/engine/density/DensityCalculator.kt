package tech.foyang.pisca.core.domain.engine.density

import tech.foyang.pisca.core.model.species.DensityParameters

/**
 * La densité (G5) : charge d'un bac en kg/m³, et volume conseillé pour une mise en charge, à partir de la
 * survie attendue et du poids visé (A §0.8). Les seuils viennent du pack.
 */
public class DensityCalculator(
    private val parameters: DensityParameters,
) {
    public fun maxKgPerM3(renewal: WaterRenewal): Double =
        when (renewal) {
            WaterRenewal.Static -> parameters.maxKgPerM3Static.value
            WaterRenewal.Daily -> parameters.maxKgPerM3DailyRenewal.value
        }

    /** La charge d'un bac de [volumeM3] m³ qui porte [biomassKg] kg. */
    public fun densityKgPerM3(
        biomassKg: Double,
        volumeM3: Double,
    ): Double {
        require(volumeM3 > 0) { "volume positif attendu : $volumeM3" }
        require(biomassKg >= 0) { "biomasse négative : $biomassKg" }
        return biomassKg / volumeM3
    }

    /** La biomasse en fin de cycle de [fishCount] poissons mis en charge, au poids visé [targetWeightG]. */
    public fun finalBiomassKg(
        fishCount: Long,
        targetWeightG: Double,
    ): Double {
        require(fishCount >= 0 && targetWeightG > 0) { "effectif et poids visé : $fishCount, $targetWeightG" }
        return fishCount * parameters.expectedSurvival.value * targetWeightG / GRAMS_PER_KG
    }

    /** Le volume d'eau conseillé pour porter cette biomasse finale sans dépasser la densité maximale. */
    public fun recommendedVolumeM3(
        fishCount: Long,
        targetWeightG: Double,
        renewal: WaterRenewal,
    ): Double = finalBiomassKg(fishCount, targetWeightG) / maxKgPerM3(renewal)

    private companion object {
        /** Conversion d'unité, pas une valeur zootechnique (liste blanche de R10). */
        const val GRAMS_PER_KG = 1_000.0
    }
}
