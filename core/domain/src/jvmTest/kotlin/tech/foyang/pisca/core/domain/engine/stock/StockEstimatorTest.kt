package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.model.Estimate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class StockEstimatorTest {
    private val estimator = StockEstimator(RealSpeciesPack.parameters.mortality)
    private val start = LocalDate(2026, 6, 1)

    private fun day(n: Int) = start.plus(DatePeriod(days = n))

    @Test
    fun `le jour d'un comptage, la fourchette est nulle`() {
        val fish = estimator.estimate(start, 300, listOf(StockEvent.Count(day(10), 290)), day(10)).fish
        assertEquals(Estimate.exact(290), fish)
    }

    @Test
    fun `un bac vide reste à zéro, sans fourchette`() {
        assertEquals(Estimate.exact(0), estimator.estimate(start, 0, emptyList(), day(30)).fish)
    }

    @Test
    fun `après un comptage, morts et ventes repartent du nombre compté`() {
        val events =
            listOf(
                StockEvent.Deaths(day(5), 10),
                StockEvent.Count(day(20), 280),
                StockEvent.Deaths(day(21), 3),
                StockEvent.Sale(day(22), 7),
            )
        val estimate = estimator.estimate(start, 300, events.reversed(), day(22))
        assertEquals(270, estimate.fish.value)
        assertEquals(2, estimate.daysSinceCount)
    }

    @Test
    fun `deux événements du même jour gardent l'ordre de leur saisie`() {
        val countThenDeaths = listOf(StockEvent.Count(day(3), 100), StockEvent.Deaths(day(3), 2))
        assertEquals(98, estimator.estimate(start, 120, countThenDeaths, day(3)).fish.value)
        assertEquals(100, estimator.estimate(start, 120, countThenDeaths.reversed(), day(3)).fish.value)
    }

    @Test
    fun `la borne basse ne descend pas sous zéro`() {
        val fish = estimator.estimate(start, 1, emptyList(), day(3_000)).fish
        assertEquals(0, fish.low)
    }

    @Test
    fun `propriété - la fourchette ne s'élargit que vers le bas, et s'élargit avec les jours`() {
        var previousLow = Long.MAX_VALUE
        for (n in 0..400 step 5) {
            val fish = estimator.estimate(start, 300, emptyList(), day(n)).fish
            assertEquals(300, fish.high)
            assertTrue(fish.low <= previousLow)
            previousLow = fish.low
        }
    }

    @Test
    fun `au jour le jour, des morts au-dessus de l'effectif ne sont pas refusés et élargissent le haut`() {
        val estimate = estimator.estimate(start, 10, listOf(StockEvent.Sale(day(1), 8), StockEvent.Deaths(day(2), 5)), day(2))
        assertEquals(Estimate(value = 0, low = 0, high = 3), estimate.fish)
        assertEquals(setOf(StockSignal.CountAdvised), estimate.signals)
    }

    @Test
    fun `sans comptage, l'excédent se cumule - 12 vendus sur 10, puis 3 morts, max 5 (ADR-006 §5)`() {
        val events = listOf(StockEvent.Sale(day(1), 12), StockEvent.Deaths(day(2), 3))
        assertEquals(Estimate(value = 0, low = 0, high = 5), estimator.estimate(start, 10, events, day(2)).fish)
    }

    @Test
    fun `après un comptage, l'excédent repart de zéro et les sorties suivantes recomptent`() {
        val events = listOf(StockEvent.Sale(day(1), 12), StockEvent.Count(day(2), 4), StockEvent.Sale(day(3), 6))
        assertEquals(Estimate(value = 0, low = 0, high = 2), estimator.estimate(start, 10, events, day(3)).fish)
    }

    @Test
    fun `une reprise aux nombres négatifs est refusée`() {
        assertFailsWith<IllegalArgumentException> { estimator.checkTakeover(-1, 0, 0) }
        assertFailsWith<IllegalArgumentException> { estimator.checkTakeover(10, -1, 0) }
        assertFailsWith<IllegalArgumentException> { estimator.checkTakeover(10, 0, -1) }
    }

    @Test
    fun `dates hors de la période du lot et nombres négatifs refusés`() {
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, -1, emptyList(), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, emptyList(), day(-1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.Deaths(day(-1), 1)), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.Deaths(day(2), 1)), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.Deaths(day(1), -1)), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.Sale(day(1), -1)), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(start, 10, listOf(StockEvent.Count(day(1), -1)), day(1)) }
        assertFailsWith<IllegalArgumentException> { estimator.expectedSurvival(-1) }
    }
}
