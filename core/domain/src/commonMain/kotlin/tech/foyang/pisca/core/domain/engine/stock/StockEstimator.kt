package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.domain.engine.midpoint
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.species.MortalityParameters
import kotlin.math.absoluteValue
import kotlin.math.pow

/**
 * L'effectif d'un bac (G4, ADR-006 §5). La date du jour est donnée, jamais lue.
 *
 * Une seule formule, recalculée à chaque lecture :
 * - la base « entre `a` et `b` » est la dernière mise en charge, déclaration ou comptage total (`a = b` quand le
 *   nombre est connu) ; ce qui la précède ne compte plus ;
 * - `S` : les morts et ventes placés après elle ; `P` : le plus grand `n + sorties d'avant lui` des comptages partiels
 *   de `n` poissons placés après elle, 0 sans comptage partiel ;
 * - `bas = max(a, S, P)`, `haut = max(b, P)` ; `central = ⌊(bas + haut) / 2⌋ − S` et `max = haut − S`, ou
 *   `central = 0` et `max = S − haut` quand il en est sorti plus que `haut` ;
 * - `min` est la plus haute des preuves (la base, chaque comptage partiel), diminuée de ses propres morts non vues :
 *   `m − ⌈m × u × j⌉`, `u` = `mortality.undeclaredDailyRate`, `j` jours depuis cette preuve, le plafond calculé
 *   exactement (140 poissons, 100 jours : 7, pas 8) ;
 * - [StockSignal.CountAdvised] dès que `S > max(a, P)` ou `P > b` ;
 * - [StockSignal.EstimatedSale] dès qu'une vente de `S` n'a qu'un nombre estimé.
 *
 * Au jour le jour, une vente ou des morts au-dessus de l'effectif estimé ne sont jamais refusés : les poissons
 * existaient, c'est l'estimation qui était trop basse (décision de la coordination du 2026-12-26, PRD §4).
 * Seule la reprise en cours de cycle, saisie en totaux, est refusée quand ils sont impossibles ([checkTakeover]).
 */
public class StockEstimator(
    private val mortality: MortalityParameters,
) {
    /** L'effectif d'un lot dont le nombre de départ est connu, sans déclaration « je ne sais pas » : il a toujours une valeur. */
    public fun estimate(
        stockedOn: LocalDate,
        stockedCount: Long,
        events: List<StockEvent>,
        today: LocalDate,
    ): StockEstimate {
        require(events.none { it is StockEvent.DeclaredUnknown }) { "effectif déclaré inconnu : lire read()" }
        return (read(stockedOn, stockedCount, events, today) as StockReading.Known).estimate
    }

    /**
     * L'effectif, ou « inconnu ». [stockedCount] est `null` si le nombre de départ n'est pas connu (CA-10.6). [events]
     * est donné dans l'ordre du journal, `occurredAt` puis `seq` : il départage les événements d'un même jour.
     */
    public fun read(
        stockedOn: LocalDate,
        stockedCount: Long?,
        events: List<StockEvent>,
        today: LocalDate,
    ): StockReading {
        require(stockedCount == null || stockedCount >= 0) { "mise en charge négative : $stockedCount" }
        require(stockedOn <= today && events.all { it.date in stockedOn..today }) { "événement hors de la période du lot" }
        require(events.all { it.count() >= 0 }) { "nombre négatif dans un événement" }
        // Tri stable : deux événements du même jour gardent leur ordre.
        val sorted = events.sortedBy { it.date }
        val bases = sorted.map { it.base() }
        val at = bases.indexOfLast { it != null }
        // Sans déclaration ni comptage total, la base est la mise en charge ; `getOrNull(-1)` rend `null`.
        val base = bases.getOrNull(at) ?: Base(stockedOn, stockedCount?.let { it..it }, EstimateBasis.Default)
        val evidence = evidence(sorted.drop(at + 1), today)
        if (base.range == null) return StockReading.Unknown(evidence.floor)
        val estimate = estimate(base, base.range, evidence, today)
        val declared = sorted.getOrNull(at) as? StockEvent.Declared
        val before = declared?.let { read(stockedOn, stockedCount, sorted.take(at), it.date) } as? StockReading.Known
        val contradicts = before != null && (declared.low > before.estimate.fish.high || declared.high < before.estimate.fish.low)
        return StockReading.Known(
            if (contradicts) estimate.copy(signals = estimate.signals + StockSignal.DeclarationContradicts) else estimate,
        )
    }

    private fun estimate(
        base: Base,
        range: LongRange,
        evidence: Evidence,
        today: LocalDate,
    ): StockEstimate {
        val out = evidence.out
        val seen = evidence.seen
        val high = maxOf(range.last, seen)
        val days = base.date.daysUntil(today)
        val proven = afterUnseen((range.first - out).coerceAtLeast(0), days)
        // Le milieu tronqué : exact, un nombre de poissons tient sans perte dans un Double.
        val middle = midpoint(maxOf(range.first, out, seen).toDouble(), high.toDouble()).toLong()
        return StockEstimate(
            fish =
                Estimate(
                    value = (middle - out).coerceAtLeast(0),
                    low = maxOf(proven, evidence.floor ?: 0),
                    high = (high - out).absoluteValue,
                ),
            basis = base.basis,
            daysSinceCount = days,
            signals =
                buildSet {
                    if (out > maxOf(range.first, seen) || seen > range.last) add(StockSignal.CountAdvised)
                    if (evidence.estimatedSale) add(StockSignal.EstimatedSale)
                },
        )
    }

    private fun evidence(
        after: List<StockEvent>,
        today: LocalDate,
    ): Evidence {
        var out = 0L
        val proofs = mutableListOf<Pair<LocalDate, Long>>()
        for (event in after) {
            if (event is StockEvent.PartialCount) proofs += event.date to event.count + out else out += event.count()
        }
        return Evidence(
            out = out,
            seen = proofs.maxOfOrNull { it.second } ?: 0,
            floor = proofs.maxOfOrNull { (date, proof) -> afterUnseen((proof - out).coerceAtLeast(0), date.daysUntil(today)) },
            estimatedSale = after.any { it is StockEvent.Sale && it.estimated },
        )
    }

    /** [fish] poissons prouvés il y a [days] jours, moins les morts non vues depuis. */
    private fun afterUnseen(
        fish: Long,
        days: Int,
    ): Long {
        // En entiers, depuis le décimal écrit dans le pack : en Double, 140 × 0,0005 × 100 vaut 7,000000000000001.
        return (fish - mortality.undeclaredDailyRate.value.ceilTimes(fish * days)).coerceAtLeast(0)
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
            is StockEvent.PartialCount -> count
            is StockEvent.Declared, is StockEvent.DeclaredUnknown -> 0
        }

    private fun StockEvent.base(): Base? =
        when (this) {
            is StockEvent.Count -> Base(date, count..count, EstimateBasis.Count)
            is StockEvent.Declared -> Base(date, low..high, EstimateBasis.Declared)
            is StockEvent.DeclaredUnknown -> Base(date, null, EstimateBasis.Declared)
            is StockEvent.Deaths, is StockEvent.Sale, is StockEvent.PartialCount -> null
        }

    /** D'où part le calcul ; [range] est `null` quand l'effectif est inconnu. */
    private data class Base(
        val date: LocalDate,
        val range: LongRange?,
        val basis: EstimateBasis,
    )

    /** Depuis la base : `S`, `P`, et la plus haute preuve d'un comptage partiel aujourd'hui (`null` sans aucun). */
    private class Evidence(
        val out: Long,
        val seen: Long,
        val floor: Long?,
        /** Une vente de `S` n'a qu'un nombre estimé. */
        val estimatedSale: Boolean,
    )
}
