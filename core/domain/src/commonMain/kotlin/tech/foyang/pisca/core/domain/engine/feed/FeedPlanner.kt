package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.engine.twin.HeldCurve
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * L'aliment prévu jour par jour jusqu'à la récolte (A §0.6, méthode 1 ; CA-61.1) :
 * `N(d) × W(d) × ration(W(d), T) × k`, avec `N(d) = N × (1 − m)^(d − d0)` et `W(d)` lu sur [HeldCurve], au
 * même endroit que le jumeau. Chaque jour se ventile sur le granulé de son poids ; sa quantité s'arrondit au
 * gramme, une fois.
 *
 * Un lot hors de la courbe a toujours son plan : au-delà de son dernier point, le poids est tenu, et le jour porte
 * le signal du jumeau ; la ration, la rupture et la date de commande restent calculées.
 */
public class FeedPlanner(
    private val ration: RationEngine,
    private val temperatureC: Double,
    private val pace: FeedingPace = FeedingPace.Normal,
    private val table: RationTable = RationTable.Proposed,
) {
    /** Du jour [days].first au jour [days].last du cycle, compris ; [fishAtStart] poissons au premier. */
    public fun plan(
        stockedOn: LocalDate,
        days: IntRange,
        fishAtStart: Double,
        dailyMortality: Double,
        growth: HeldCurve,
    ): List<PlannedFeed> {
        val fromDay = days.first
        require(fromDay >= 0 && !days.isEmpty()) { "période vide ou négative : $days" }
        require(fishAtStart >= 0 && dailyMortality in 0.0..1.0) { "effectif et mortalité dans leurs bornes attendus" }
        return days.map { day ->
            val weight = growth.weightAt(day)
            val fish = fishAtStart * (1 - dailyMortality).pow(day - fromDay)
            val perFish = ration.recommend(1, weight.grams, temperatureC, pace, table)
            PlannedFeed(stockedOn.plus(day, DateTimeUnit.DAY), perFish.pelletMm, (perFish.dailyG * fish).roundToLong(), weight.signals)
        }
    }
}
