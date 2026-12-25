package tech.foyang.pisca.core.domain.engine.fcr

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class FcrCalculatorTest {
    private val calculator = FcrCalculator(RealSpeciesPack.parameters.fcr)

    @Test
    fun `sans gain de biomasse, l'indice n'a pas de sens`() {
        assertNull(calculator.fcr(FcrPeriod(feedKg = 10.0, startBiomassKg = 50.0, endBiomassKg = 50.0)))
        assertNull(calculator.fcr(FcrPeriod(feedKg = 0.0, startBiomassKg = 0.0, endBiomassKg = 0.0)))
    }

    @Test
    fun `1,6 est encore moyen, au-delà mauvais`() {
        assertEquals(FcrClass.Average, calculator.classify(1.6))
        assertEquals(FcrClass.Bad, calculator.classify(1.6001))
        assertEquals(FcrClass.Average, calculator.classify(1.2001))
    }

    @Test
    fun `une masse négative est refusée`() {
        assertFailsWith<IllegalArgumentException> { FcrPeriod(feedKg = -1.0, startBiomassKg = 0.0, endBiomassKg = 1.0) }
    }
}
