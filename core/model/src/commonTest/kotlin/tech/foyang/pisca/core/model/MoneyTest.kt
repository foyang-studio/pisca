package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MoneyTest {
    private val xaf = CurrencyCode.XAF

    @Test
    fun `les opérations restent en entiers dans la même devise`() {
        assertEquals(Money(192_550, xaf), Money(194_000, xaf) - Money(1_450, xaf))
        assertEquals(Money(-1_450, xaf), -Money(1_450, xaf))
        assertTrue(Money(-1, xaf).isNegative)
    }

    @Test
    fun `deux devises ne s'additionnent pas`() {
        assertFailsWith<IllegalArgumentException> { Money(1, xaf) + Money(1, CurrencyCode.of("EUR")) }
    }

    @Test
    fun `un code ISO 4217 a trois lettres capitales`() {
        assertEquals("XOF", CurrencyCode.of("XOF").code)
        assertFailsWith<IllegalArgumentException> { CurrencyCode.of("xaf") }
        assertFailsWith<IllegalArgumentException> { CurrencyCode.of("FCFA") }
    }

    @Test
    fun `une estimation tient dans sa fourchette`() {
        assertTrue(Estimate.exact(235).isExact)
        assertFalse(Estimate(235, 230, 241).isExact)
        assertFailsWith<IllegalArgumentException> { Estimate(250, 230, 241) }
    }

    @Test
    fun `un débordement lève une exception au lieu de rendre un montant faux`() {
        val max = Money(Long.MAX_VALUE, CurrencyCode.XAF)
        val min = Money(Long.MIN_VALUE, CurrencyCode.XAF)
        val one = Money(1, CurrencyCode.XAF)
        assertFailsWith<ArithmeticException> { max + one }
        assertFailsWith<ArithmeticException> { min - one }
        assertFailsWith<ArithmeticException> { -min }
        assertEquals(Money(Long.MAX_VALUE - 1, CurrencyCode.XAF), max - one)
    }
}
