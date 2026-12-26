package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Revue de la #27 : un produit qui déborderait d'un Long ne doit ni lever au calcul, ni donner un résultat faux. */
class ExactDecimalOverflowTest {
    private val rate = ExactDecimal(5, 4)

    @Test
    fun `le plafond d'un taux de neuf décimales au plus ne déborde pour aucun effectif ni aucune durée`() {
        assertEquals(500_000_000_000_000, rate.ceilTimes(1_000_000_000_000_000_000))
        assertEquals(500_000_000_000_001, rate.ceilTimes(1_000_000_000_000_000_001))
        // Long.MAX_VALUE = 9 223 372 036 854 775 807 ; × 5 / 10 000 = 4 611 686 018 427 387,9035 → 4 611 686 018 427 388.
        assertEquals(4_611_686_018_427_388, rate.ceilTimes(Long.MAX_VALUE))
        assertEquals(Long.MAX_VALUE, ExactDecimal.ONE.ceilTimes(Long.MAX_VALUE))
        val nine = ExactDecimal(999_999_999, ExactDecimal.MAX_RATE_SCALE)
        // MAX × (1 − 10^−9) = MAX − 9 223 372 036,85… : plafond MAX − 9 223 372 036.
        assertEquals(9_223_372_027_631_403_771, nine.ceilTimes(Long.MAX_VALUE))
    }

    @Test
    fun `au-delà, un débordement lève, jamais un résultat faux`() {
        assertFailsWith<ArithmeticException> { ExactDecimal(3, 0).ceilTimes(Long.MAX_VALUE) }
        assertFailsWith<ArithmeticException> { ExactDecimal(999_999_999_999_999_999, 18).ceilTimes(Long.MAX_VALUE) }
    }

    @Test
    fun `la comparaison d'une fraction ne fait aucun produit, même aux bornes d'un Long`() {
        val big = Long.MAX_VALUE
        assertTrue(ExactDecimal.ONE.compareFraction(big, big - 1) > 0)
        assertTrue(ExactDecimal.ONE.compareFraction(big - 1, big) < 0)
        assertEquals(0, ExactDecimal.ONE.compareFraction(big, big))
        // 1,2 = 6 / 5 : 6 × 10^17 / 5 × 10^17 tombe juste, un gramme de plus ou de moins départage.
        val threshold = ExactDecimal(12, 1)
        assertEquals(0, threshold.compareFraction(600_000_000_000_000_000, 500_000_000_000_000_000))
        assertTrue(threshold.compareFraction(600_000_000_000_000_001, 500_000_000_000_000_000) > 0)
        assertTrue(threshold.compareFraction(599_999_999_999_999_999, 500_000_000_000_000_000) < 0)
        // Mêmes parties entières, restes à départager par la fraction continue.
        assertTrue(ExactDecimal(1_234_567, 6).compareFraction(1_234_568, 1_000_000) > 0)
        assertTrue(ExactDecimal(1_234_567, 6).compareFraction(1_234_566, 1_000_000) < 0)
        assertEquals(0, ExactDecimal.ZERO.compareFraction(0, big))
        assertTrue(ExactDecimal.ZERO.compareFraction(1, big) > 0)
    }

    @Test
    fun `une fraction négative est sous tout nombre positif, un nombre négatif est refusé`() {
        assertTrue(rate.compareFraction(-1, 2) < 0)
        assertFailsWith<IllegalArgumentException> { ExactDecimal(-5, 4).compareFraction(1, 2) }
    }
}
