package tech.foyang.pisca.core.domain.engine.fcr

/**
 * Ce qu'il faut pour l'indice de consommation d'une période, en kilogrammes : l'aliment distribué, la
 * biomasse au début et à la fin, et celle qui est sortie du bac pendant la période (morts retirés, ventes).
 */
public data class FcrPeriod(
    val feedKg: Double,
    val startBiomassKg: Double,
    val endBiomassKg: Double,
    val deadBiomassKg: Double = 0.0,
    val soldBiomassKg: Double = 0.0,
) {
    init {
        require(listOf(feedKg, startBiomassKg, endBiomassKg, deadBiomassKg, soldBiomassKg).all { it >= 0 }) { "masses négatives : $this" }
    }

    /** Le gain de biomasse de la période : ce qui reste, plus ce qui est sorti, moins ce qui était là. */
    public val gainKg: Double get() = endBiomassKg + deadBiomassKg + soldBiomassKg - startBiomassKg
}
