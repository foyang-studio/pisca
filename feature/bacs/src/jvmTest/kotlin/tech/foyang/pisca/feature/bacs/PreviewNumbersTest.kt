package tech.foyang.pisca.feature.bacs

import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockEvent
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals

/** L'image de la fiche montre ce que l'app calcule de ses propres événements, pas un nombre écrit à la main (R8). */
class PreviewNumbersTest {
    @Test
    fun `l'effectif de l'image est celui de ses evenements`() {
        val current = checkNotNull(stockedSheet.overview.current)
        val events =
            stockedSheet.events.asReversed().mapNotNull { event ->
                when (val entry = event.entry) {
                    is HusbandryEntry.Deaths -> StockEvent.Deaths(event.date, entry.count)
                    is HusbandryEntry.StockDeclared -> entry.range?.let { StockEvent.Declared(event.date, it.first, it.last) }
                    else -> null
                }
            }
        assertEquals(2, events.size)
        val species = checkNotNull(runBlocking { EmbeddedFarmPacks().species("clarias-gariepinus") })
        val batch = current.batch.details
        val read = StockEstimator(species.parameters.mortality).read(batch.stockedOn, batch.stockedCount, events, current.today)
        assertEquals(read, current.stock)
    }
}
