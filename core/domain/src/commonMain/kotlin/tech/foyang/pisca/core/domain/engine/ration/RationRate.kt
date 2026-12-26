package tech.foyang.pisca.core.domain.engine.ration

/** Le pourcentage de la biomasse à donner par jour, et ce que le moteur a dû signaler pour l'obtenir. */
public data class RationRate(
    val pctOfBiomass: Double,
    val warnings: Set<RationWarning>,
)
