package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.species.GrowthCurve
import tech.foyang.pisca.core.model.species.TwinParameters
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sign

/**
 * La courbe prévue contre les pesées réelles, avec l'écart en % (CA-12.4) et les pesées incohérentes (PRD §4 :
 * un poids moyen multiplié par `weighing.implausibleGrowthFactor` ou plus en `weighing.implausibleWithinDays`
 * jours, comparé à chaque pesée antérieure de cette fenêtre). La chute est signalée de même : un poids divisé par
 * le même facteur ou plus dans la même fenêtre (extension du PRD, décision de la coordination en l'absence du
 * fondateur).
 */
public class GrowthTracker(
    private val curve: GrowthCurve,
    private val parameters: TwinParameters,
    private val tableLimitG: Double,
) {
    private val planned = GrowthModel(curve)

    public fun track(weighings: List<Weighing>): GrowthTrack {
        val sorted = weighings.sortedBy { it.day }
        val spread = parameters.curveOnlySpreadPct.value / PERCENT
        return GrowthTrack(
            forecast =
                curve.points.map { point ->
                    TrackPoint(
                        point.day,
                        Estimate(
                            point.grams.roundToLong(),
                            (point.grams * (1 - spread)).coerceAtLeast(0.0).roundToLong(),
                            (point.grams * (1 + spread)).roundToLong(),
                        ),
                    )
                },
            weighings = sorted.mapIndexed { index, w -> TrackWeighing(w.day, w.meanG.roundToLong(), implausible(sorted.take(index), w)) },
            gapPercent = sorted.lastOrNull()?.let(::gapPercent),
            tableLimitG = tableLimitG.roundToLong(),
        )
    }

    /** L'écart d'une pesée à la courbe prévue au même jour, en % arrondi, le demi s'éloignant de zéro. */
    public fun gapPercent(weighing: Weighing): Int? =
        planned.weightAt(weighing.day.toDouble())?.let { expected ->
            val gap = (weighing.meanG / expected - 1) * PERCENT
            (sign(gap) * abs(gap).roundToLong()).toInt()
        }

    private fun implausible(
        earlier: List<Weighing>,
        weighing: Weighing,
    ): Boolean =
        earlier.any {
            val factor = parameters.implausibleGrowthFactor.value
            weighing.day - it.day <= parameters.implausibleWithinDays.value &&
                (weighing.meanG >= it.meanG * factor || it.meanG >= weighing.meanG * factor)
        }

    private companion object {
        const val PERCENT = 100.0
    }
}
