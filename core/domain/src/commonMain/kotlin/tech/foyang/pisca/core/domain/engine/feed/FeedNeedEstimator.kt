package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.model.species.FcrThresholds
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Les deux méthodes d'A §0.6 sur la même période (décision de la coordination sur G6.1, en l'absence du fondateur).
 *
 * La production se compte comme l'indice de consommation (G2) : biomasse du dernier jour, moins celle du premier,
 * plus celle des morts. Les poissons morts entre le jour d et le jour d + 1 sortent au poids du jour d + 1. Au-delà
 * de la courbe, le poids est tenu au dernier connu, comme dans [FeedPlanner]. La production s'arrondit au gramme,
 * une fois ; la méthode 2 en est le produit par `fcr.target`, arrondi au gramme supérieur.
 */
public class FeedNeedEstimator(
    private val planner: FeedPlanner,
    private val fcr: FcrThresholds,
) {
    /** Mêmes entrées que [FeedPlanner.plan]. */
    public fun need(
        stockedOn: LocalDate,
        days: IntRange,
        fishAtStart: Double,
        dailyMortality: Double,
        growth: GrowthModel,
    ): FeedNeed {
        val byRation = planner.plan(stockedOn, days, fishAtStart, dailyMortality, growth).sumOf { it.grams }
        var weight = growth.weightAt(days.first.toDouble()) ?: error("jour ${days.first} hors de la courbe")
        val startBiomass = fishAtStart * weight
        var fish = fishAtStart
        var dead = 0.0
        for (day in days.drop(1)) {
            weight = growth.weightAt(day.toDouble()) ?: weight
            val next = fishAtStart * (1 - dailyMortality).pow(day - days.first)
            dead += (fish - next) * weight
            fish = next
        }
        val production = (fish * weight - startBiomass + dead).roundToLong()
        val gain = production.takeIf { it > 0 }
        val aboveBad = gain != null && fcr.bad.value.compareFraction(byRation, gain) > 0
        return FeedNeed(
            byRationG = byRation,
            byTargetFcrG = gain?.let { fcr.target.value.ceilTimes(it) } ?: 0,
            productionG = production,
            impliedFcr = gain?.let { byRation.toDouble() / it },
            signals = if (aboveBad) setOf(FeedNeedSignal.ImpliedFcrAboveBad) else emptySet(),
        )
    }
}
