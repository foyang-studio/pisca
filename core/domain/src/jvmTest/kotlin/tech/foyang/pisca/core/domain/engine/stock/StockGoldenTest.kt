package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * G4 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. G4.4 porte sur la reprise saisie en
 * totaux ; G4.6 à G4.8 sur la saisie au jour le jour (décision de la coordination du 2026-12-26).
 */
class StockGoldenTest {
    private val estimator = StockEstimator(RealSpeciesPack.parameters.mortality)
    private val stockedOn = LocalDate(2026, 6, 1)

    /** 05 §8 ne date pas le cas : on le place au jour 142 du cycle, celui de G10.3. */
    private val today = stockedOn.plus(DatePeriod(days = 142))
    private val events =
        listOf(StockEvent.Deaths(stockedOn.plus(DatePeriod(days = 30)), 22), StockEvent.Sale(stockedOn.plus(DatePeriod(days = 120)), 40))

    @Test
    fun `G4_1 - reprise de 05 §8, N0 300, morts 22, vendus 40, N 238 dans sa fourchette`() {
        val fish = estimator.estimate(stockedOn, 300, events, today).fish
        assertEquals(238, fish.value)
        assertTrue(238 in fish.low..fish.high)
    }

    @Test
    fun `G4_2 et G4_3 - sans comptage la fourchette est plus large qu'après un comptage de 236 il y a 2 jours`() {
        val uncounted = estimator.estimate(stockedOn, 300, events, today)
        val counted = estimator.estimate(stockedOn, 300, events + StockEvent.Count(today.plus(DatePeriod(days = -2)), 236), today)
        assertEquals(236, counted.fish.value)
        assertEquals(EstimateBasis.Count, counted.basis)
        assertEquals(EstimateBasis.Default, uncounted.basis)
        assertTrue(uncounted.fish.high - uncounted.fish.low > counted.fish.high - counted.fish.low)
        // Valeurs de l'ADR-006 §5 : ⌈238 × 0,0005 × 142⌉ = 17 et ⌈236 × 0,0005 × 2⌉ = 1.
        assertEquals(221L..238L, uncounted.fish.low..uncounted.fish.high)
        assertEquals(235L..236L, counted.fish.low..counted.fish.high)
    }

    @Test
    fun `G4_5 - mortalité par défaut sur 200 jours, survie 0,9048`() {
        val survival = estimator.expectedSurvival(200)
        assertEquals(Math.pow(1 - 0.0005, 200.0), survival, 1e-12)
        assertEquals(0.9048, Math.round(survival * 10_000) / 10_000.0)
    }

    @Test
    fun `G4_4 - reprise, morts et vendus au-delà de N0, refus avec les nombres du calcul, égal à N0 accepté`() {
        assertEquals(TakeoverRefusal(300, 22, 279), estimator.checkTakeover(300, 22, 279))
        assertEquals(1, estimator.checkTakeover(300, 22, 279)!!.excess)
        assertNull(estimator.checkTakeover(300, 22, 278))
    }

    @Test
    fun `G4_6 - N0 300, morts 22, vendus 279, central 0, min 0, max 1, comptage conseillé`() {
        val estimate = estimator.estimate(stockedOn, 300, dayByDay(sold = 279), today)
        assertEquals(Estimate(value = 0, low = 0, high = 1), estimate.fish)
        assertEquals(setOf(StockSignal.CountAdvised), estimate.signals)
    }

    @Test
    fun `G4_7 - même cas, puis comptage total de 3, effectif 3, fourchette nulle, plus de signal`() {
        val estimate = estimator.estimate(stockedOn, 300, dayByDay(sold = 279) + StockEvent.Count(today, 3), today)
        assertEquals(Estimate.exact(3), estimate.fish)
        assertEquals(emptySet(), estimate.signals)
    }

    @Test
    fun `G4_8 - N0 300, morts 22, vendus 278, effectif 0, fourchette nulle, pas de signal`() {
        val estimate = estimator.estimate(stockedOn, 300, dayByDay(sold = 278), today)
        assertEquals(Estimate.exact(0), estimate.fish)
        assertEquals(emptySet(), estimate.signals)
    }

    private fun dayByDay(sold: Long) =
        listOf(StockEvent.Deaths(stockedOn.plus(DatePeriod(days = 30)), 22), StockEvent.Sale(stockedOn.plus(DatePeriod(days = 120)), sold))

    private fun untouched(
        stocked: Long,
        days: Int,
    ) = estimator.estimate(stockedOn, stocked, emptyList(), stockedOn.plus(DatePeriod(days = days))).fish

    @Test
    fun `G4_9 - 140 poissons, 100 jours sans comptage, 140 × 0,0005 × 100 = 7 exactement, min 133`() {
        assertEquals(Estimate(value = 140, low = 133, high = 140), untouched(140, 100))
        // Les deux autres cas faux relevés par la revue, où le produit tombe juste lui aussi.
        assertEquals(63, untouched(70, 200).low)
        assertEquals(1_999, untouched(2_000, 1).low)
    }

    @Test
    fun `G4_10 - 141 poissons, 100 jours, 7,05 juste au-dessus de 7, le plafond monte à 8, min 133`() {
        assertEquals(Estimate(value = 141, low = 133, high = 141), untouched(141, 100))
    }
}
