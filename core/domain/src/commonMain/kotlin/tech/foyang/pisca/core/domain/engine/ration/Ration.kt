package tech.foyang.pisca.core.domain.engine.ration

/**
 * La ration conseillée d'un bac pour un jour, en valeurs exactes : ce sont elles que l'événement enregistre
 * (ADR-006 §4). Les arrondis d'affichage (0,1 kg, demi-boîte) se font à l'écran.
 */
public data class Ration(
    val biomassG: Double,
    val pctOfBiomass: Double,
    val dailyG: Double,
    val meals: Int,
    val perMealG: Double,
    val pelletMm: String,
    val warnings: Set<RationWarning>,
    val packVersion: String,
)
