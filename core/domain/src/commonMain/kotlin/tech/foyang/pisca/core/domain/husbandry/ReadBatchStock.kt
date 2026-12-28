package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockReading

/** L'effectif d'un lot, relu depuis son journal (CA-12.1, ADR-006 §5). */
public class ReadBatchStock(
    private val journal: HusbandryJournal,
    private val estimator: StockEstimator,
) {
    /** L'effectif au jour [today]. Si l'horloge a reculé avant le dernier événement, il se lit au jour de celui-ci. */
    public suspend operator fun invoke(
        batch: Batch,
        today: LocalDate,
    ): StockReading {
        val events = journal.events(batch.farmId, batch.id, EntryKind.STOCK)
        return estimator.read(batch, events, today)
    }
}

/** L'effectif du lot au jour [today], ou au jour du dernier événement s'il est plus tard. Clôturé, il s'arrête à sa clôture. */
internal fun StockEstimator.read(
    batch: Batch,
    events: List<HusbandryEvent>,
    today: LocalDate,
): StockReading {
    val stock = events.stockEvents()
    val details = batch.details
    val day = (stock.map { it.date } + details.stockedOn + minOf(today, batch.closedOn ?: today)).max()
    return read(details.stockedOn, details.stockedCount, stock, day)
}
