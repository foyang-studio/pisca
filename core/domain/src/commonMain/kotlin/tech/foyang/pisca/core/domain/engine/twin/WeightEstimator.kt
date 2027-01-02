package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.species.GrowthCurve
import tech.foyang.pisca.core.model.species.TwinParameters
import kotlin.math.sqrt

/**
 * Le poids moyen du jumeau (ADR-006 §5, CA-12.2, CA-10.3) :
 * - avec une pesée : la pesée prolongée par le taux de croissance spécifique de la courbe, recalée sur elle. La
 *   demi-largeur, en %, est la dispersion de l'échantillon (± z × écart-type / √n avec les poids individuels,
 *   sinon `weighing.defaultSpreadPct`) plus `growth.driftPctPerDay` par jour écoulé depuis la pesée ;
 * - sans pesée : la courbe du pack au jour du cycle, à ± `growth.curveOnlySpreadPct`. Le poids dit à la mise en charge
 *   la recale, comme une pesée du jour 0 ; mais personne n'a pesé, donc la base reste la courbe et sa fourchette aussi.
 *
 * Le poids central se lit sur [HeldCurve], comme le plan d'aliment : tenu au bout de la courbe, prolongé sous son
 * premier point. Une pesée de `sampling.reminderDays` jours ou plus porte [WeightSignal.StaleWeighing].
 *
 * Les deux sources de la fourchette s'additionnent : c'est la lecture prudente de l'ADR, qui ne dit pas comment
 * les combiner. La borne basse ne descend pas sous zéro.
 */
public class WeightEstimator(
    private val curve: GrowthCurve,
    private val parameters: TwinParameters,
) {
    /** [stockedG] est le poids moyen dit à la mise en charge, `null` s'il ne l'a pas été. Une pesée, [last], le remplace. */
    public fun estimate(
        day: Int,
        last: Weighing?,
        stockedG: Double? = null,
    ): WeightEstimate {
        require(day >= 0) { "jour du cycle négatif : $day" }
        require(last == null || last.day <= day) { "pesée postérieure au jour estimé" }
        return if (last == null) fromCurve(day, stockedG) else fromWeighing(day, last)
    }

    private fun fromCurve(
        day: Int,
        stockedG: Double?,
    ): WeightEstimate {
        val reading = HeldCurve(curve, stockedG?.let { Weighing(0, it) }).weightAt(day)
        return band(reading.grams, parameters.curveOnlySpreadPct.value, EstimateBasis.Curve, reading.signals)
    }

    private fun fromWeighing(
        day: Int,
        last: Weighing,
    ): WeightEstimate {
        val reading = HeldCurve(curve, last).weightAt(day)
        val elapsed = day - last.day
        val stale = if (elapsed >= parameters.weighingReminderDays.value) setOf(WeightSignal.StaleWeighing) else emptySet()
        return band(
            centralG = reading.grams,
            spreadPct = dispersionPct(last) + parameters.driftPctPerDay.value * elapsed,
            basis = EstimateBasis.Weighing,
            signals = reading.signals + stale,
        )
    }

    private fun dispersionPct(weighing: Weighing): Double {
        val sample = weighing.individualsG
        if (sample.size <= 1) return parameters.defaultSpreadPct.value
        val mean = sample.average()
        val variance = sample.sumOf { (it - mean) * (it - mean) } / (sample.size - 1)
        return parameters.sampleConfidenceZ.value * sqrt(variance) / sqrt(sample.size.toDouble()) / mean * PERCENT
    }

    private fun band(
        centralG: Double,
        spreadPct: Double,
        basis: EstimateBasis,
        signals: Set<WeightSignal>,
    ): WeightEstimate =
        WeightEstimate(
            centralG = centralG,
            lowG = (centralG * (1 - spreadPct / PERCENT)).coerceAtLeast(0.0),
            highG = centralG * (1 + spreadPct / PERCENT),
            basis = basis,
            signals = signals,
        )

    private companion object {
        const val PERCENT = 100.0
    }
}
