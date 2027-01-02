package tech.foyang.pisca.core.domain.tank

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.ReadBatchStock
import tech.foyang.pisca.core.domain.husbandry.currentBatches
import tech.foyang.pisca.core.domain.stocking.FarmPacks
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.TankId

/** Les lots en cours d'une ferme, chacun avec son effectif du jour, estimé par le modèle de sa propre espèce. */
public class ReadCurrentBatches(
    private val batches: BatchRepository,
    private val journal: HusbandryJournal,
    private val packs: FarmPacks,
    private val clock: FarmClock,
) {
    public suspend operator fun invoke(farm: Farm): Map<TankId, CurrentBatch> {
        val today = clock.now().toLocalDateTime(TimeZone.of(farm.timeZone)).date
        return batches
            .currentBatches(farm.id)
            .associate { it.details.tankId to read(it, today) }
    }

    private suspend fun read(
        batch: Batch,
        today: LocalDate,
    ): CurrentBatch {
        val species = batch.speciesId?.let { packs.species(it) }
        return CurrentBatch(
            batch = batch,
            today = today,
            day =
                batch.details.stockedOn
                    .daysUntil(today)
                    .coerceAtLeast(0),
            speciesNames = species?.names.orEmpty(),
            stock = species?.let { ReadBatchStock(journal, StockEstimator(it.parameters.mortality))(batch, today) },
        )
    }
}
