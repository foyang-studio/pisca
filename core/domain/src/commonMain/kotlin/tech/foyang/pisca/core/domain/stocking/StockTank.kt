package tech.foyang.pisca.core.domain.stocking

import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.Takeover
import tech.foyang.pisca.core.model.Money

/** Met un lot dans un bac : un nouveau (US-11), ou un lot déjà en cours avec les totaux connus (US-10). */
public class StockTank(
    private val batches: BatchRepository,
) {
    /**
     * Seul ce que l'éleveur a écrit est enregistré : une valeur du modèle, montrée à l'écran, ne l'est jamais.
     *
     * @throws tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException si le bac a reçu un lot entre-temps, ou
     *   n'est plus en service ; rien n'est alors écrit.
     */
    public suspend operator fun invoke(
        desk: StockingDesk,
        entry: StockingEntry,
    ): Batch {
        val problems = desk.problems(entry)
        require(problems.isEmpty()) { "saisie à corriger : $problems" }
        val farmId = desk.tank.farmId
        return if (entry.underWay) batches.takeOver(farmId, takeover(desk, entry)) else batches.start(farmId, draft(desk, entry))
    }

    private fun draft(
        desk: StockingDesk,
        entry: StockingEntry,
    ): BatchDraft =
        BatchDraft(
            tankId = desk.tank.id,
            stockedOn = checkNotNull(entry.stockedOn) { "date vérifiée par problems()" },
            stockedCount = entry.stockedCount,
            stockedWeightG = entry.stockedWeightG,
            unitPrice = entry.unitPrice?.let(desk::money),
            targetWeightG = entry.targetWeightG,
        )

    private fun takeover(
        desk: StockingDesk,
        entry: StockingEntry,
    ): Takeover =
        Takeover(
            batch = draft(desk, entry),
            deaths = entry.deaths ?: 0,
            sale = entry.sale(desk::money),
            meanWeightG = entry.meanWeightG,
            stock = entry.stock(),
            costs = entry.costs(desk::money),
        )

    private fun StockingEntry.sale(money: (Long?) -> Money): HusbandryEntry.Sale? {
        val count = soldCount.given()
        val weightG = soldWeightG.given()
        return if (count == null && weightG == null) null else HusbandryEntry.Sale(count, weightG, soldTotal?.let(money))
    }

    private fun StockingEntry.stock(): HusbandryEntry.StockDeclared? =
        when (headcount) {
            Headcount.Approximate -> HusbandryEntry.StockDeclared(checkNotNull(low)..checkNotNull(high))
            Headcount.FromStart -> null
            Headcount.Unknown -> HusbandryEntry.StockDeclared(range = null)
        }

    private fun StockingEntry.costs(money: (Long?) -> Money): HusbandryEntry.OpeningCosts? =
        if (feedBags.given() == null && otherSpending.given() == null) {
            null
        } else {
            HusbandryEntry.OpeningCosts(feedBags ?: 0, money(bagPrice), money(otherSpending))
        }
}
