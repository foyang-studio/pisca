package tech.foyang.pisca.core.model.species

/**
 * Les parties du SpeciesPack que lisent les moteurs d'élevage, en classes typées (ADR-007 §1). [packVersion]
 * est recopiée dans chaque calcul figé (ADR-006 §2).
 */
public data class SpeciesParameters(
    val packId: String,
    val packVersion: String,
    val ration: RationParameters,
    val growth: GrowthParameters,
    val fcr: FcrThresholds,
    val density: DensityParameters,
    val mortality: MortalityParameters,
    val twin: TwinParameters,
)
