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
        assertNull(calculator.fcr(FcrPeriod(feedG = 10_000, startBiomassG = 50_000, endBiomassG = 50_000)))
        assertNull(calculator.fcr(FcrPeriod(feedG = 0, startBiomassG = 0, endBiomassG = 0)))
        assertNull(calculator.classify(FcrPeriod(feedG = 10_000, startBiomassG = 50_000, endBiomassG = 40_000)))
    }

    @Test
    fun `1,6 est encore moyen, au-delà mauvais`() {
        assertEquals(FcrClass.Average, classOf(feedG = 160_000, gainG = 100_000))
        assertEquals(FcrClass.Bad, classOf(feedG = 160_001, gainG = 100_000))
        assertEquals(FcrClass.Average, classOf(feedG = 120_001, gainG = 100_000))
    }

    @Test
    fun `un indice qui tombe juste sur un seuil se classe exactement, pas sur sa division en Double`() {
        // Gain 1 065 760 g : 1 278 912 g d'aliment font 1,2 exactement, 1 705 216 g font 1,6. En kilos Double,
        // le gain vaut 1 065,7599999999998 et l'indice 1,2000000000000004 : « moyen » au lieu de « bon ».
        val good =
            FcrPeriod(feedG = 1_278_912, startBiomassG = 435_177, endBiomassG = 1_454_954, deadBiomassG = 6_220, soldBiomassG = 39_763)
        assertEquals(FcrClass.Good, calculator.classify(good))
        assertEquals(FcrClass.Average, calculator.classify(good.copy(feedG = 1_705_216)))
        assertEquals(FcrClass.Bad, calculator.classify(good.copy(feedG = 1_705_217)))
    }

    private fun classOf(
        feedG: Long,
        gainG: Long,
    ) = calculator.classify(FcrPeriod(feedG = feedG, startBiomassG = 0, endBiomassG = gainG))

    @Test
    fun `classes au bord, à un gramme près`() {
        assertEquals(FcrClass.Good, classOf(feedG = 120_000, gainG = 100_000))
    }

    @Test
    fun `une masse négative est refusée`() {
        assertFailsWith<IllegalArgumentException> { FcrPeriod(feedG = -1, startBiomassG = 0, endBiomassG = 1_000) }
    }
}
