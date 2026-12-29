package tech.foyang.pisca.core.domain.husbandry

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockEvent
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

/** Les règles pures de l'élevage : ce qu'une saisie accepte, et ce que les moteurs en lisent. */
class HusbandryRulesTest {
    private val start = LocalDate(2027, 1, 1)
    private val today = LocalDate(2027, 1, 11)
    private val xaf = CurrencyCode.XAF

    private fun event(
        entry: HusbandryEntry,
        reversed: Boolean = false,
        id: PiscaId = PiscaId.new(),
    ) = HusbandryEvent(id, entry, Instant.parse("2027-01-11T05:00:00Z"), today, RecordSource.Entry, reversed)

    private val meal = FedMeal(today, LocalTime(7, 0), MealSlot(1, 4), FeedQuantity.Grams(500), FeedingMode.Satiety)

    @Test
    fun `une saisie incohérente est refusée`() {
        val tank = TankId.new()
        val minus = Money(-1, xaf)
        val zero = Money(0, xaf)
        val refused =
            listOf(
                { BatchDraft(tank, start, stockedCount = 0) },
                { BatchDraft(tank, start, stockedWeightG = 0) },
                { BatchDraft(tank, start, unitPrice = minus) },
                { BatchDraft(tank, start, targetWeightG = 0) },
                { HusbandryEntry.Meal(meal.copy(appetite = Appetite.AteFast)) },
                { MealReference(-1, "2.5.0") },
                { HusbandryEntry.Deaths(0) },
                { HusbandryEntry.Sale(null) },
                { HusbandryEntry.Sale(0) },
                { HusbandryEntry.Sale(1, weightG = 0) },
                { HusbandryEntry.Sale(1, total = minus) },
                { HusbandryEntry.Sale(1, countEstimated = true) },
                { HusbandryEntry.Sale(null, 1_800, countEstimated = true) },
                { HusbandryEntry.Count(-1) },
                { HusbandryEntry.StockDeclared(-1L..5L) },
                { HusbandryEntry.StockDeclared(5L..4L) },
                { HusbandryEntry.OpeningCosts(-1, zero, zero) },
                { HusbandryEntry.OpeningCosts(1, minus, zero) },
                { HusbandryEntry.OpeningCosts(1, zero, minus) },
                { HusbandryEntry.OpeningCosts(1, zero, Money(0, CurrencyCode.of("XOF"))) },
                { WeighingSample.Together(0, 5) },
                { WeighingSample.Together(5, 0) },
                { WeighingSample.OneByOne(emptyList()) },
                { WeighingSample.OneByOne(listOf(5, 0)) },
                { WeighingSample.Estimated(0) },
            )
        refused.forEachIndexed { index, build -> assertFailsWith<IllegalArgumentException>("saisie n° $index") { build() } }
    }

    @Test
    fun `chaque événement donne au moteur ce qu'il attend, un événement annulé rien`() {
        val entries =
            listOf(
                HusbandryEntry.Deaths(2),
                HusbandryEntry.Sale(3, 1_800),
                HusbandryEntry.Sale(4, 1_800, countEstimated = true),
                HusbandryEntry.Sale(null, 1_800),
                HusbandryEntry.Count(100),
                HusbandryEntry.Count(90, partial = true),
                HusbandryEntry.StockDeclared(150L..200L),
                HusbandryEntry.StockDeclared(null),
                HusbandryEntry.Meal(meal),
                HusbandryEntry.Appetite(PiscaId.new(), Appetite.AteFast),
                HusbandryEntry.Weighing(WeighingSample.Estimated(600)),
                HusbandryEntry.OpeningCosts(1, Money(1, xaf), Money(1, xaf)),
            )
        val expected =
            listOf(
                StockEvent.Deaths(today, 2),
                StockEvent.Sale(today, 3),
                StockEvent.Sale(today, 4, estimated = true),
                StockEvent.DeclaredUnknown(today),
                StockEvent.Count(today, 100),
                StockEvent.PartialCount(today, 90),
                StockEvent.Declared(today, 150, 200),
                StockEvent.DeclaredUnknown(today),
            )
        assertEquals(expected, entries.map { event(it) }.stockEvents())
        assertEquals(emptyList(), entries.map { event(it, reversed = true) }.stockEvents())
    }

    @Test
    fun `les pesées sont au jour du cycle, avec leur poids moyen`() {
        val samples = listOf(WeighingSample.Together(10, 6_100), WeighingSample.OneByOne(listOf(580, 620)), WeighingSample.Estimated(590))
        val events = samples.map { event(HusbandryEntry.Weighing(it)) }
        val weighings = (events + events.first().copy(reversed = true) + event(HusbandryEntry.Deaths(1))).weighings(start)
        assertEquals(listOf(610.0, 600.0, 590.0), weighings.map { it.meanG })
        assertEquals(setOf(10), weighings.map { it.day }.toSet())
        assertEquals(listOf(580.0, 620.0), weighings[1].individualsG)
    }

    @Test
    fun `un repas porte le dernier appétit noté en vigueur, un repas annulé disparaît avec le sien`() {
        val fed = event(HusbandryEntry.Meal(meal))

        fun noted(
            appetite: Appetite,
            reversed: Boolean = false,
        ) = event(HusbandryEntry.Appetite(fed.id, appetite), reversed)
        assertEquals(listOf(meal), listOf(fed).fedMeals())
        val history = listOf(fed, noted(Appetite.AteFast), noted(Appetite.Leftover), noted(Appetite.Refused, reversed = true))
        assertEquals(listOf(meal.copy(appetite = Appetite.Leftover)), history.fedMeals())
        assertEquals(emptyList(), listOf(fed.copy(reversed = true), noted(Appetite.Refused)).fedMeals())
    }

    @Test
    fun `l'effectif lit seulement ce qui le change, et jamais avant le dernier événement`() =
        runTest {
            val asked = mutableListOf<Set<EntryKind>>()
            val journal =
                object : HusbandryJournal {
                    override suspend fun record(
                        farmId: FarmId,
                        batchId: BatchId,
                        entry: HusbandryEntry,
                        at: Instant?,
                        source: RecordSource,
                    ) = error("lecture seule")

                    override suspend fun reverse(
                        farmId: FarmId,
                        batchId: BatchId,
                        event: HusbandryEvent,
                    ) = error("lecture seule")

                    override suspend fun events(
                        farmId: FarmId,
                        batchId: BatchId,
                        kinds: Set<EntryKind>,
                    ) = listOf(event(HusbandryEntry.Deaths(5))).also { asked += kinds }
                }
            val batch = Batch(BatchId.new(), FarmId.new(), BatchDraft(TankId.new(), start, 300))
            val read = ReadBatchStock(journal, StockEstimator(RealSpeciesPack.parameters.mortality))
            val back = read(batch, LocalDate(2026, 12, 1)) as StockReading.Known
            assertEquals(read(batch, today), back)
            assertEquals(295, back.estimate.fish.value)
            assertEquals(EntryKind.STOCK, asked.toSet().single())
        }
}
