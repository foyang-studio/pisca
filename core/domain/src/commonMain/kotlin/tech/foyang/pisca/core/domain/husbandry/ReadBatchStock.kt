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
        val events = journal.events(batch.farmId, batch.id, EntryKind.STOCK).stockEvents()
        val details = batch.details
        val day = (events.map { it.date } + details.stockedOn + today).max()
        return estimator.read(details.stockedOn, details.stockedCount, events, day)
    }
}
