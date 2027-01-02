package tech.foyang.pisca.core.domain.stocking

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.StockSignal
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Ce que l'écran dit avant d'enregistrer, avec le vrai pack : jamais un chiffre inventé, jamais un refus de trop. */
class StockingDeskTest {
    private val today = LocalDate(2026, 12, 29)

    private suspend fun desk(volumeLiters: Long = 4_000): StockingDesk =
        StockingDesk(
            tank =
                Tank(
                    TankId.new(),
                    FarmId.new(),
                    "Bac 1",
                    TankType.Tarp,
                    TankShape.Known(volumeLiters),
                    volumeLiters,
                    FeedingMode.Satiety,
                ),
            today = today,
            currency = CurrencyCode.XAF,
            species = EmbeddedFarmPacks().species("clarias-gariepinus"),
            underWay = true,
            occupied = false,
        )

    /** L'exemple de CA-10.2 : 300 le 20 juillet, 22 morts, 40 vendus, 600 g, 9 sacs à 19 500 F. */
    private val example =
        StockingEntry(
            underWay = true,
            stockedOn = LocalDate(2026, 7, 20),
            headcount = Headcount.FromStart,
            stockedCount = 300,
            unitPrice = 150,
            deaths = 22,
            soldCount = 40,
            meanWeightG = 600,
            feedBags = 9,
            bagPrice = 19_500,
            otherSpending = 10_000,
        )

    private fun approximate(
        low: Long?,
        high: Long?,
    ) = StockingEntry(underWay = true, stockedOn = LocalDate(2026, 7, 20), low = low, high = high)

    private fun StockingPreview.fish(): Estimate = assertIs<StockReading.Known>(stock).estimate.fish

    @Test
    fun `l'exemple du cahier donne 238, environ 143 kg et le coût engagé (CA-10_2)`() =
        runTest {
            val desk = desk()
            assertEquals(emptyList(), desk.problems(example))
            val preview = desk.preview(example)
            assertEquals(238, preview.fish().value)
            assertEquals(142_800, assertNotNull(preview.biomassG).value)
            assertEquals(Money(300 * 150 + 9 * 19_500 + 10_000, CurrencyCode.XAF), preview.spent)
            assertEquals(162, preview.day)
            assertNull(preview.load)
        }

    @Test
    fun `sans pesée, le poids vient de la courbe et sa fourchette est plus large (CA-10_3)`() =
        runTest {
            val desk = desk()
            val weighed = assertNotNull(desk.preview(example).weight)
            val guessed = assertNotNull(desk.preview(example.copy(meanWeightG = null)).weight)
            assertEquals(EstimateBasis.Weighing to EstimateBasis.Curve, weighed.basis to guessed.basis)
            assertTrue((guessed.highG - guessed.lowG) / guessed.centralG > (weighed.highG - weighed.lowG) / weighed.centralG)
        }

    @Test
    fun `le poids dit à l'achat déplace l'estimation annoncée, une pesée le remplace`() =
        runTest {
            val desk = desk()
            val unweighed = example.copy(meanWeightG = null)
            val typical = assertNotNull(desk.preview(unweighed).weight).centralG
            val told = assertNotNull(desk.preview(unweighed.copy(stockedWeightG = 30)).weight)
            assertEquals(EstimateBasis.Curve, told.basis)
            assertTrue(told.centralG > typical, "${told.centralG} g, contre $typical g sans le dire")
            assertEquals(desk.preview(example).weight, desk.preview(example.copy(stockedWeightG = 30)).weight)
        }

    @Test
    fun `une fourchette suffit, sans nombre de départ (CA-10_6)`() =
        runTest {
            val desk = desk()
            val entry = approximate(150, 200)
            assertEquals(emptyList(), desk.problems(entry))
            assertEquals(Estimate(175, 150, 200), desk.preview(entry).fish())
            assertNull(desk.preview(entry).spent)
            // Un prix sans nombre ne fait pas une dépense de zéro.
            assertNull(desk.preview(entry.copy(unitPrice = 150)).spent)
        }

    @Test
    fun `« je ne sais pas » s'accepte, et rien n'est inventé`() =
        runTest {
            val desk = desk()
            val entry = example.copy(headcount = Headcount.Unknown, stockedCount = null)
            assertEquals(emptyList(), desk.problems(entry))
            val preview = desk.preview(entry)
            assertIs<StockReading.Unknown>(preview.stock)
            assertNull(preview.biomassG)
            // Le coût engagé reste affiché, sans l'achat dont le nombre manque.
            assertEquals(Money(9 * 19_500 + 10_000, CurrencyCode.XAF), preview.spent)
        }

    @Test
    fun `des ventes connues en kilos seulement laissent l'effectif inconnu, sauf s'il est donné`() =
        runTest {
            val desk = desk()
            val sold = example.copy(soldCount = null, soldWeightG = 24_000)
            assertEquals(emptyList(), desk.problems(sold))
            assertIs<StockReading.Unknown>(desk.preview(sold).stock)
            val counted = sold.copy(headcount = Headcount.Approximate, low = 200, high = 240)
            assertEquals(220, desk.preview(counted).fish().value)
        }

    @Test
    fun `plus de partis que de départ se refuse seulement quand l'effectif s'en déduit`() =
        runTest {
            val desk = desk()
            val wrong = example.copy(deaths = 280)
            assertEquals(listOf(StockingProblem.MoreGoneThanStocked), desk.problems(wrong))
            assertEquals(TakeoverRefusal(300, 280, 40), desk.preview(wrong).impossible)
            assertNull(desk.preview(wrong).stock)
            assertEquals(emptyList(), desk.problems(example.copy(deaths = 260)))

            val declared = wrong.copy(headcount = Headcount.Approximate, low = 150, high = 200)
            assertEquals(emptyList(), desk.problems(declared))
            val reading = assertIs<StockReading.Known>(desk.preview(declared).stock)
            assertTrue(StockSignal.DeclarationContradicts in reading.estimate.signals)
        }

    @Test
    fun `une date, une fourchette ou un achat incomplets se disent, un vide jamais`() =
        runTest {
            val desk = desk()
            assertEquals(listOf(StockingProblem.DateMissing, StockingProblem.RangeIncomplete), desk.problems(desk.blank()))
            assertEquals(StockingPreview(), desk.preview(desk.blank()))
            val tomorrow = LocalDate(2026, 12, 30)
            assertEquals(listOf(StockingProblem.DateInFuture), desk.problems(approximate(1, 2).copy(stockedOn = tomorrow)))
            assertNull(desk.preview(approximate(1, 2).copy(stockedOn = tomorrow)).day)
            assertEquals(listOf(StockingProblem.RangeIncomplete), desk.problems(approximate(150, null)))
            assertEquals(listOf(StockingProblem.RangeIncomplete), desk.problems(approximate(null, 200)))
            assertEquals(listOf(StockingProblem.RangeReversed), desk.problems(approximate(200, 150)))
            assertNull(desk.preview(approximate(200, 150)).stock)
            assertEquals(listOf(StockingProblem.StartCountMissing), desk.problems(example.copy(stockedCount = null)))

            val base = approximate(150, 200)
            assertEquals(listOf(StockingProblem.SaleWithoutQuantity), desk.problems(base.copy(soldTotal = 5_000)))
            assertEquals(emptyList(), desk.problems(base.copy(soldTotal = 5_000, soldWeightG = 2_000)))
            assertEquals(emptyList(), desk.problems(base.copy(soldTotal = 5_000, soldCount = 2)))
            assertEquals(listOf(StockingProblem.BagsIncomplete), desk.problems(base.copy(feedBags = 9)))
            assertEquals(listOf(StockingProblem.BagsIncomplete), desk.problems(base.copy(bagPrice = 19_500)))
            assertEquals(emptyList(), desk.problems(base.copy(feedBags = 0)))
        }

    @Test
    fun `un zéro écrit là où il ne veut rien dire se corrige`() =
        runTest {
            val desk = desk()
            val zeros = approximate(0, 0).copy(stockedCount = 0, stockedWeightG = 0, targetWeightG = 0, meanWeightG = 0)
            assertEquals(
                listOf(
                    StockingProblem.StartCountZero,
                    StockingProblem.StockedWeightZero,
                    StockingProblem.TargetWeightZero,
                    StockingProblem.MeanWeightZero,
                ),
                desk.problems(zeros),
            )
        }

    @Test
    fun `un lot neuf commence aujourd'hui, et ne demande rien d'autre`() =
        runTest {
            val blank = desk().copy(underWay = false).blank()
            assertEquals(today, blank.stockedOn)
            assertEquals(emptyList(), desk().problems(blank))
            assertIs<StockReading.Unknown>(desk().preview(blank).stock)
            assertNull(desk().preview(blank).load)
        }

    @Test
    fun `un lot neuf ignore ce qui ne vaut que pour un lot en cours`() =
        runTest {
            val desk = desk()
            val entry = example.copy(underWay = false, deaths = 900, low = 5, high = 1)
            assertEquals(emptyList(), desk.problems(entry))
            val preview = desk.preview(entry)
            assertNull(preview.weight)
            assertNull(preview.impossible)
            assertEquals(Money(45_000, CurrencyCode.XAF), preview.spent)
        }

    @Test
    fun `la charge à la récolte se dit avant d'enregistrer, avec le volume conseillé (CA-11_3)`() =
        runTest {
            val entry = StockingEntry(underWay = false, stockedOn = today, stockedCount = 300, targetWeightG = 500)
            val roomy = assertNotNull(desk(4_000).preview(entry).load)
            assertFalse(roomy.tooDense)
            assertEquals(33.75, roomy.kgPerM3, 1e-9)
            assertEquals(3.375, roomy.recommendedM3, 1e-9)
            assertEquals(40.0, roomy.maxKgPerM3)
            assertTrue(assertNotNull(desk(3_000).preview(entry).load).tooDense)
            // Sans poids visé, celui du pack : 800 g.
            assertEquals(5.4, assertNotNull(desk().preview(entry.copy(targetWeightG = null)).load).recommendedM3, 1e-9)
        }

    @Test
    fun `une espèce sans modèle s'enregistre sans estimation`() =
        runTest {
            val desk = desk().copy(species = null)
            assertEquals(emptyList(), desk.problems(example))
            val preview = desk.preview(example)
            assertNull(preview.stock)
            assertNull(preview.weight)
            assertNotNull(preview.spent)
            assertNull(desk.preview(example.copy(underWay = false)).load)
        }
}
