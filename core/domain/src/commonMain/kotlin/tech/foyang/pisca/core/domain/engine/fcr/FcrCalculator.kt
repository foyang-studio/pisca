package tech.foyang.pisca.core.domain.engine.fcr

import tech.foyang.pisca.core.model.species.FcrThresholds

/**
 * L'indice de consommation (G2) : aliment distribué divisé par le gain de biomasse, morts retirés et ventes
 * compris (A §0.6-0.7). Sans gain, l'indice n'a pas de sens : le calculateur rend `null`.
 */
public class FcrCalculator(
    private val thresholds: FcrThresholds,
) {
    /** L'indice, pour l'afficher. La classe ne se décide pas sur ce nombre arrondi mais sur la fraction exacte. */
    public fun fcr(period: FcrPeriod): Double? = period.gainG.takeIf { it > 0 }?.let { period.feedG.toDouble() / it }

    /**
     * « Bon » jusqu'à `fcr.good` compris, « mauvais » au-delà de `fcr.bad`, « moyen » entre les deux. La fraction
     * aliment / gain est comparée aux seuils en entiers : un indice de 1,2 exactement reste « bon », même quand sa
     * division en `Double` donne 1,2000000000000002. `null` sans gain.
     */
    public fun classify(period: FcrPeriod): FcrClass? {
        val gain = period.gainG.takeIf { it > 0 } ?: return null
        return when {
            thresholds.good.value.compareFraction(period.feedG, gain) <= 0 -> FcrClass.Good
            thresholds.bad.value.compareFraction(period.feedG, gain) > 0 -> FcrClass.Bad
            else -> FcrClass.Average
        }
    }
}
