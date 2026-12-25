package tech.foyang.pisca.core.domain.engine.fcr

import tech.foyang.pisca.core.model.species.FcrThresholds

/**
 * L'indice de consommation (G2) : aliment distribué divisé par le gain de biomasse, morts retirés et ventes
 * compris (A §0.6-0.7). Sans gain, l'indice n'a pas de sens : le calculateur rend `null`.
 */
public class FcrCalculator(
    private val thresholds: FcrThresholds,
) {
    public fun fcr(period: FcrPeriod): Double? = period.gainKg.takeIf { it > 0 }?.let { period.feedKg / it }

    /** « Bon » jusqu'à `fcr.good` compris, « mauvais » au-delà de `fcr.bad`, « moyen » entre les deux. */
    public fun classify(fcr: Double): FcrClass =
        when {
            fcr <= thresholds.good.value -> FcrClass.Good
            fcr > thresholds.bad.value -> FcrClass.Bad
            else -> FcrClass.Average
        }
}
