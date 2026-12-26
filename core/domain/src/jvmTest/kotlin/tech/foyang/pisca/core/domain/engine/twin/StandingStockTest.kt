package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class StandingStockTest {
    private val xaf = { minor: Long -> Money(minor, CurrencyCode.XAF) }

    @Test
    fun `la valeur s'arrondit une fois, le demi vers le haut`() {
        val value = { grams: Long, price: Long -> StandingStock.value(Estimate.exact(grams), xaf(price)).minor.value }
        assertEquals(2, value(1, 2_300))
        assertEquals(3, value(1, 2_500))
        assertEquals(2, value(1, 2_499))
        assertEquals(0, value(0, 2_300))
        assertEquals(0, value(1_000, 0))
    }

    @Test
    fun `un prix négatif est refusé, un produit qui déborde lève`() {
        assertFailsWith<IllegalArgumentException> { StandingStock.value(Estimate.exact(1), xaf(-1)) }
        assertFailsWith<IllegalArgumentException> { StandingStock.value(Estimate(1, -1, 1), xaf(1)) }
        assertFailsWith<ArithmeticException> { StandingStock.value(Estimate.exact(Long.MAX_VALUE / 2), xaf(3)) }
    }

    @Test
    fun `la biomasse est le produit des bornes`() {
        val weight = WeightEstimate(100.0, 90.0, 110.0, EstimateBasis.Weighing)
        assertEquals(Estimate(1_000, 720, 1_210), StandingStock.biomassG(Estimate(10, 8, 11), weight))
    }

    @Test
    fun `coût engagé - alevins, aliment et autres dépenses, exacts`() {
        assertEquals(xaf(225_500), EngagedCost.of(300, xaf(150), 9, xaf(19_500), xaf(5_000)))
        assertFailsWith<IllegalArgumentException> { EngagedCost.of(-1, xaf(150), 9, xaf(19_500), xaf(0)) }
        assertFailsWith<IllegalArgumentException> { EngagedCost.of(1, xaf(150), -9, xaf(19_500), xaf(0)) }
        assertFailsWith<ArithmeticException> { EngagedCost.of(Long.MAX_VALUE, xaf(2), 0, xaf(0), xaf(0)) }
        assertEquals(xaf(0), EngagedCost.of(0, xaf(150), 0, xaf(19_500), xaf(0)))
    }

    @Test
    fun `calendrier - jour 0 à la mise en charge, date nulle hors de la courbe`() {
        val stocked = LocalDate(2026, 7, 20)
        assertEquals(0, CycleCalendar.cycleDay(stocked, stocked))
        assertFailsWith<IllegalArgumentException> { CycleCalendar.cycleDay(stocked, LocalDate(2026, 7, 19)) }
        val model = GrowthModel(RealSpeciesPack.parameters.growth.defaultCurve)
        // 605 g est le point du jour 126 : 20 juillet + 126 jours.
        assertEquals(LocalDate(2026, 11, 23), CycleCalendar.dateAtWeight(stocked, model, 605.0))
        assertNull(CycleCalendar.dateAtWeight(stocked, model, 1_000.0))
    }
}
