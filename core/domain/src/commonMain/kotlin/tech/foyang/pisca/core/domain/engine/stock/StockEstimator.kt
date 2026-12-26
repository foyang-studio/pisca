package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.species.MortalityParameters
import kotlin.math.pow

/**
 * L'effectif d'un bac (G4, ADR-006 §5). La date du jour est donnée, jamais lue.
 *
 * - `brut = N0 − morts déclarés − vendus − écarts de comptage` ;
 * - `central = max(0, brut)` et `excédent = max(0, −brut)` ;
 * - après un comptage total la fourchette est nulle, puis elle s'élargit vers le bas avec les morts non vues :
 *   `min = central − ⌈central × u × j⌉`, `j` jours depuis le dernier comptage (la mise en charge en est un),
 *   `u` = `mortality.undeclaredDailyRate`, le plafond calculé exactement (140 poissons, 100 jours : 7, pas 8) ;
 * - `max = central + excédent`. Un excédent signale [StockSignal.CountAdvised] ; un comptage le remet à zéro.
 *
 * Au jour le jour, une vente ou des morts au-dessus de l'effectif estimé ne sont jamais refusés : les poissons
 * existaient, c'est l'estimation qui était trop basse (décision de la coordination du 2026-12-26, PRD §4).
 * Seule la reprise en cours de cycle, saisie en totaux, est refusée quand ils sont impossibles ([checkTakeover]).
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
        var raw = stockedCount
        var lastCount = stockedOn
        var counted = false
        // Tri stable : deux événements du même jour gardent l'ordre de leur saisie.
        for (event in events.sortedBy { it.date }) {
            when (event) {
                is StockEvent.Deaths -> {
                    raw -= event.count
                }

                is StockEvent.Sale -> {
                    raw -= event.count
                }

                is StockEvent.Count -> {
                    raw = event.count
                    lastCount = event.date
                    counted = true
                }
            }
        }
        val central = raw.coerceAtLeast(0)
        val excess = (-raw).coerceAtLeast(0)
        val days = lastCount.daysUntil(today)
        // En entiers, depuis le décimal écrit dans le pack : en Double, 140 × 0,0005 × 100 vaut 7,000000000000001.
        val unseen = mortality.undeclaredDailyRate.value.ceilTimes(central * days)
        return StockEstimate(
            fish = Estimate(value = central, low = (central - unseen).coerceAtLeast(0), high = central + excess),
            basis = if (counted) EstimateBasis.Count else EstimateBasis.Default,
            daysSinceCount = days,
            signals = if (excess > 0) setOf(StockSignal.CountAdvised) else emptySet(),
        )
    }

    /**
     * La validation d'une reprise en cours de cycle (PRD §4, G4.4) : des totaux de morts et de vendus au-delà de
     * l'effectif de départ sont refusés ; égaux, ils sont acceptés. `null` quand la reprise est possible.
     */
    public fun checkTakeover(
        stockedCount: Long,
        deaths: Long,
        sold: Long,
    ): TakeoverRefusal? {
        require(stockedCount >= 0 && deaths >= 0 && sold >= 0) { "nombres négatifs dans la reprise" }
        return TakeoverRefusal(stockedCount, deaths, sold).takeIf { it.excess > 0 }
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
