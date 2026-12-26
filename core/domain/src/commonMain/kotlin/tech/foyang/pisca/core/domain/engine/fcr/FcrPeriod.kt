package tech.foyang.pisca.core.domain.engine.fcr

/**
 * Ce qu'il faut pour l'indice de consommation d'une période, en grammes entiers, comme les événements les
 * stockent (ADR-006 §4) : l'aliment distribué, la biomasse au début et à la fin, et celle qui est sortie du bac
 * pendant la période (morts retirés, ventes). En grammes, le gain est exact et la classe se décide sans arrondi.
 */
public data class FcrPeriod(
    val feedG: Long,
    val startBiomassG: Long,
    val endBiomassG: Long,
    val deadBiomassG: Long = 0,
    val soldBiomassG: Long = 0,
) {
    init {
        require(listOf(feedG, startBiomassG, endBiomassG, deadBiomassG, soldBiomassG).all { it >= 0 }) { "masses négatives : $this" }
    }

    /** Le gain de biomasse de la période : ce qui reste, plus ce qui est sorti, moins ce qui était là. */
    public val gainG: Long get() = endBiomassG + deadBiomassG + soldBiomassG - startBiomassG
}
