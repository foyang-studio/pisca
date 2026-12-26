package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tech.foyang.pisca.core.model.feed.OrderTiming

/**
 * Le stock d'aliment contre le plan (G6, A §0.6, CA-61.1, CA-61.2, règle R2), par granulé et en grammes entiers.
 * La date du jour est donnée, jamais lue.
 *
 * Le jour même, le moteur ne lit pas le plan : il reçoit [remainingTodayG], ce qui reste à servir aujourd'hui,
 * par granulé, et le prend sur le stock avant les jours suivants, tirés du plan. Le soir, après le dernier repas,
 * c'est zéro et le calcul tombe sur G6.2 ; le matin, la ration du jour compte (décision de la coordination, en
 * l'absence du fondateur).
 */
public class FeedForecaster(
    private val timing: OrderTiming,
) {
    public fun forecast(
        today: LocalDate,
        plan: List<PlannedFeed>,
        remainingTodayG: Map<String, Long>,
        stockG: Map<String, Long>,
        bagG: Map<String, Long>,
    ): List<PelletForecast> {
        val quantities = remainingTodayG.values + stockG.values
        require(quantities.all { it >= 0 } && bagG.values.all { it > 0 }) { "reste, stock positifs ou nuls, sacs positifs attendus" }
        val todays = remainingTodayG.filterValues { it > 0 }.map { (pellet, grams) -> PlannedFeed(today, pellet, grams) }
        val ahead = todays + plan.filter { it.date > today }.sortedBy { it.date }
        return (ahead.map { it.pelletMm } + stockG.keys).distinct().map { pellet ->
            val days = ahead.filter { it.pelletMm == pellet }
            val stock = stockG[pellet] ?: 0
            var eaten = 0L
            val rupture = days.firstOrNull { day -> (eaten + day.grams > stock).also { eaten += day.grams } }?.date
            val need = days.sumOf { it.grams }
            val missing = (need - stock).coerceAtLeast(0)
            val bags =
                if (missing == 0L) {
                    0L
                } else {
                    val bag = requireNotNull(bagG[pellet]) { "poids du sac de $pellet absent" }
                    missing / bag + if (missing % bag == 0L) 0 else 1
                }
            val orderBy = rupture?.minus(timing.supplierLeadDays + timing.safetyDays, DateTimeUnit.DAY)
            PelletForecast(
                pelletMm = pellet,
                stockG = stock,
                needG = need,
                missingG = missing,
                bags = bags,
                ruptureOn = rupture,
                orderBy = orderBy,
                orderNow = orderBy != null && orderBy <= today,
            )
        }
    }
}
