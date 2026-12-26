package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.species.GrowthCurve
import tech.foyang.pisca.core.model.species.TwinParameters
import kotlin.math.sqrt

/**
 * Le poids moyen du jumeau (ADR-006 §5, CA-12.2, CA-10.3) :
 * - avec une pesée : la pesée prolongée par le taux de croissance spécifique de la courbe, recalée sur elle. La
 *   demi-largeur, en %, est la dispersion de l'échantillon (± z × écart-type / √n avec les poids individuels,
 *   sinon `weighing.defaultSpreadPct`) plus `growth.driftPctPerDay` par jour écoulé depuis la pesée ;
 * - sans pesée : la courbe du pack au jour du cycle, à ± `growth.curveOnlySpreadPct`.
 *
 * Les deux sources de la fourchette s'additionnent : c'est la lecture prudente de l'ADR, qui ne dit pas comment
 * les combiner. La borne basse ne descend pas sous zéro.
 */
public class WeightEstimator(
    private val curve: GrowthCurve,
    private val parameters: TwinParameters,
) {
    private val planned = GrowthModel(curve)

    public fun estimate(
        day: Int,
        last: Weighing?,
    ): WeightEstimate {
        require(day >= 0) { "jour du cycle négatif : $day" }
        require(last == null || last.day <= day) { "pesée postérieure au jour estimé" }
        return if (last == null) fromCurve(day) else fromWeighing(day, last)
    }

    private fun fromCurve(day: Int): WeightEstimate {
        val onCurve = planned.weightAt(day.toDouble())
        return band(
            centralG = onCurve ?: curve.points.last().grams,
            spreadPct = parameters.curveOnlySpreadPct.value,
            basis = EstimateBasis.Curve,
            beyond = onCurve == null,
        )
    }

    private fun fromWeighing(
        day: Int,
        last: Weighing,
    ): WeightEstimate {
        // Le jour même, la pesée telle quelle : le recalage aller-retour y ajouterait une erreur d'arrondi.
        val recalibrated = planned.recalibrate(last.day.toDouble(), last.meanG)
        val projected = if (day == last.day) last.meanG else recalibrated?.weightAt(day.toDouble())
        val drift = parameters.driftPctPerDay.value * (day - last.day)
        return band(
            // Recalée mais au bout de la courbe : son dernier poids ; pesée hors de la courbe : la pesée.
            centralG = projected ?: if (recalibrated != null) curve.points.last().grams else last.meanG,
            spreadPct = dispersionPct(last) + drift,
            basis = EstimateBasis.Weighing,
            beyond = projected == null,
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
        beyond: Boolean,
    ): WeightEstimate =
        WeightEstimate(
            centralG = centralG,
            lowG = (centralG * (1 - spreadPct / PERCENT)).coerceAtLeast(0.0),
            highG = centralG * (1 + spreadPct / PERCENT),
            basis = basis,
            signals = if (beyond) setOf(WeightSignal.BeyondCurve) else emptySet(),
        )

    private companion object {
        const val PERCENT = 100.0
    }
}
