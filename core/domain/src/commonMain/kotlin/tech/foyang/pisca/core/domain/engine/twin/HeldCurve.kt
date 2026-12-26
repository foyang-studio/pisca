package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.model.species.GrowthCurve
import kotlin.math.exp
import kotlin.math.ln

/**
 * Le poids moyen au jour du cycle, lu au même endroit par le jumeau ([WeightEstimator]) et par le plan d'aliment
 * (`FeedPlanner`, `FeedNeedEstimator`), pour qu'ils ne divergent pas. La courbe est recalée sur [anchor], la
 * dernière pesée, s'il y en a une ; sinon c'est la courbe du pack.
 * - Au-delà du dernier point (lot en retard gardé après la fin de la courbe, ou en avance sur elle), le poids est
 *   tenu au dernier point, avec [WeightSignal.BeyondCurve]. Une pesée au-dessus du dernier point est tenue telle
 *   quelle.
 * - Une pesée sous le premier point suit le taux de croissance spécifique du premier segment jusqu'à rejoindre la
 *   courbe, puis la courbe ; [WeightSignal.BelowCurveStart] tant qu'elle est en dessous.
 *
 * Le jour de la pesée, c'est la pesée telle quelle : le recalage aller-retour y ajouterait une erreur d'arrondi.
 */
public class HeldCurve(
    curve: GrowthCurve,
    private val anchor: Weighing? = null,
) {
    private val first = curve.points.first()
    private val last = curve.points.last()
    private val firstSgr =
        curve.points
            .zipWithNext()
            .first()
            .let { (a, b) -> ln(b.grams / a.grams) / (b.day - a.day) }

    // Le modèle recalé ; pour une pesée sous la courbe, recalé sur le jour où elle rejoint le premier point.
    private val model: GrowthModel? =
        when {
            anchor == null -> GrowthModel(curve)
            anchor.meanG < first.grams -> GrowthModel(curve).recalibrate(anchor.day + joinDays(anchor.meanG), first.grams)
            else -> GrowthModel(curve).recalibrate(anchor.day.toDouble(), anchor.meanG)
        }

    public fun weightAt(day: Int): WeightReading {
        require(day >= 0 && (anchor == null || day >= anchor.day)) { "jour $day négatif ou avant la pesée" }
        return when {
            anchor != null && day == anchor.day -> {
                WeightReading(anchor.meanG, signalsOf(anchor.meanG))
            }

            anchor != null && anchor.meanG < first.grams && day - anchor.day < joinDays(anchor.meanG) -> {
                WeightReading(anchor.meanG * exp(firstSgr * (day - anchor.day)), setOf(WeightSignal.BelowCurveStart))
            }

            model == null -> {
                WeightReading(anchor?.meanG ?: last.grams, setOf(WeightSignal.BeyondCurve))
            }

            // Le jour d'une pesée sur la courbe est sur la courbe ; après lui, seul le bout de la courbe peut manquer.
            else -> {
                model.weightAt(day.toDouble())?.let { WeightReading(it, emptySet()) }
                    ?: WeightReading(last.grams, setOf(WeightSignal.BeyondCurve))
            }
        }
    }

    /**
     * Le jour du cycle, fractionnaire, où le poids lu ici atteint [targetG] ; `null` si la courbe n'y va pas. Sous le
     * premier point, au taux du premier segment, comme [weightAt]. Une pesée au-dessus de la courbe qui a déjà
     * dépassé [targetG] l'a atteint le jour de la pesée.
     */
    public fun dayFor(targetG: Double): Double? {
        require(targetG > 0) { "poids visé positif attendu : $targetG" }
        return when {
            anchor != null && anchor.meanG < first.grams && targetG < first.grams -> anchor.day + ln(targetG / anchor.meanG) / firstSgr
            model == null -> anchor?.takeIf { targetG <= it.meanG }?.day?.toDouble()
            else -> model.dayFor(targetG)
        }
    }

    private fun signalsOf(grams: Double): Set<WeightSignal> =
        when {
            grams < first.grams -> setOf(WeightSignal.BelowCurveStart)
            grams > last.grams -> setOf(WeightSignal.BeyondCurve)
            else -> emptySet()
        }

    // Les jours qu'il faut, au taux du premier segment, pour aller de [grams] au premier point.
    private fun joinDays(grams: Double): Double = ln(first.grams / grams) / firstSgr
}
