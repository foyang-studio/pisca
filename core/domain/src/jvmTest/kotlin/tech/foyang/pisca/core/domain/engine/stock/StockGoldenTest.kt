package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.model.EstimateBasis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * G4 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. G4.4 (morts et vendus au-delà de N0)
 * attend une décision : le golden demande un refus, le PRD (cas limites) autorise la vente et recale.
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
}
