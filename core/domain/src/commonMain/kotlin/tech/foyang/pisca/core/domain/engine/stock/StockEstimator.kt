package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.species.MortalityParameters
import kotlin.math.ceil
import kotlin.math.pow

/**
 * L'effectif d'un bac (G4, ADR-006 §5). `central = N0 − morts déclarés − vendus − écarts de comptage` ; après
 * un comptage total la fourchette est nulle, puis elle s'élargit vers le bas seulement, avec les morts non
 * vues : `min = central − ⌈central × u × j⌉`, `j` jours depuis le dernier comptage (la mise en charge en est
 * un), `u` = `mortality.undeclaredDailyRate`. La date du jour est donnée, jamais lue.
 */
public class StockEstimator(
    private val mortality: MortalityParameters,
) {
    public fun estimate(
        stockedOn: LocalDate,
        stockedCount: Long,
        events: List<StockEvent>,
        today: LocalDate,
    ): StockEstimate {
        require(stockedCount >= 0) { "mise en charge négative : $stockedCount" }
        require(stockedOn <= today && events.all { it.date in stockedOn..today }) { "événement hors de la période du lot" }
        require(events.all { it.count() >= 0 }) { "nombre négatif dans un événement" }
        var central = stockedCount
        var lastCount = stockedOn
        var counted = false
        // Tri stable : deux événements du même jour gardent l'ordre de leur saisie.
        for (event in events.sortedBy { it.date }) {
            when (event) {
                is StockEvent.Deaths -> {
                    central -= event.count
                }

                is StockEvent.Sale -> {
                    central -= event.count
                }

                is StockEvent.Count -> {
                    central = event.count
                    lastCount = event.date
                    counted = true
                }
            }
            check(central >= 0) { "plus de poissons sortis que de poissons dans le bac, le ${event.date}" }
        }
        val days = lastCount.daysUntil(today)
        val unseen = ceil(central * mortality.undeclaredDailyRate.value * days).toLong()
        return StockEstimate(
            fish = Estimate(value = central, low = (central - unseen).coerceAtLeast(0), high = central),
            basis = if (counted) EstimateBasis.Count else EstimateBasis.Default,
            daysSinceCount = days,
        )
    }

    /** La survie attendue après [days] jours au taux `mortality.defaultDailyRate` : `(1 − m)^jours`. */
    public fun expectedSurvival(days: Int): Double {
        require(days >= 0) { "nombre de jours négatif : $days" }
        return (1 - mortality.defaultDailyRate.value).pow(days)
    }

    private fun StockEvent.count(): Long =
        when (this) {
            is StockEvent.Deaths -> count
            is StockEvent.Sale -> count
            is StockEvent.Count -> count
        }
}
