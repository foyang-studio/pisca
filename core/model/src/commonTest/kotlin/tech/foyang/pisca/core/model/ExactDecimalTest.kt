package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExactDecimalTest {
    private fun d(text: String) = ExactDecimal.parse(text)!!

    @Test
    fun `le texte du pack se lit exactement, en forme réduite`() {
        assertEquals(ExactDecimal(5, 4), d("0.0005"))
        assertEquals(ExactDecimal(5, 4), d("5e-4"))
        assertEquals(ExactDecimal(5, 4), d("5.0E-4"))
        assertEquals(ExactDecimal(12, 1), d("1.20"))
        assertEquals(ExactDecimal(32, 0), d("32"))
        assertEquals(ExactDecimal(3200, 0), d("3.2e3"))
        assertEquals(ExactDecimal(-15, 1), d("-1.5"))
        assertEquals(ExactDecimal.ZERO, d("0.000"))
        assertEquals("0.0005", d("5e-4").toString())
        assertEquals("-1.5", d("-1.5").toString())
        assertEquals("32", d("32").toString())
        assertEquals(0.0005, d("0.0005").toDouble())
    }

    @Test
    fun `un texte qui n'est pas un décimal représentable est refusé`() {
        listOf("", "abc", "1.", ".5", "1e", "1e-x", "0.0000000000000000001", "99999999999999999999", "1e30").forEach {
            assertNull(ExactDecimal.parse(it), it)
        }
        assertFailsWith<IllegalArgumentException> { ExactDecimal(1, -1) }
        assertFailsWith<IllegalArgumentException> { ExactDecimal(1, 19) }
    }

    @Test
    fun `le plafond d'un produit qui tombe juste ne monte pas, juste au-dessus il monte`() {
        val rate = d("0.0005")
        assertEquals(7, rate.ceilTimes(140L * 100))
        assertEquals(8, rate.ceilTimes(141L * 100))
        assertEquals(7, rate.ceilTimes(70L * 200))
        assertEquals(1, rate.ceilTimes(2_000))
        assertEquals(1, rate.ceilTimes(1))
        assertEquals(0, rate.ceilTimes(0))
        assertFailsWith<IllegalArgumentException> { rate.ceilTimes(-1) }
        assertFailsWith<IllegalArgumentException> { d("-0.5").ceilTimes(1) }
        assertFailsWith<ArithmeticException> { d("9").ceilTimes(Long.MAX_VALUE) }
    }

    @Test
    fun `propriété - le plafond exact égale celui de l'arithmétique entière, sur tout le balayage de la revue`() {
        val rate = d("0.0005")
        for (n in 1L..5_000L step 7) {
            for (days in 1L..365L) {
                val exact = (n * days * 5 + 9_999) / 10_000
                assertEquals(exact, rate.ceilTimes(n * days), "$n poissons, $days jours")
            }
        }
    }

    @Test
    fun `une fraction se compare exactement à un seuil`() {
        val good = d("1.2")
        assertEquals(0, good.compareFraction(1_278_912, 1_065_760))
        assertTrue(good.compareFraction(1_278_913, 1_065_760) > 0)
        assertTrue(good.compareFraction(1_278_911, 1_065_760) < 0)
        assertTrue(good.compareFraction(-1, 1) < 0)
        assertFailsWith<IllegalArgumentException> { good.compareFraction(1, 0) }
    }

    @Test
    fun `deux décimaux se comparent à des échelles différentes`() {
        assertTrue(d("1.2") < d("1.25"))
        assertTrue(d("1.6") > d("1.59999"))
        assertEquals(0, d("1.2").compareTo(ExactDecimal(120, 2)))
        assertTrue(ExactDecimal.ZERO < ExactDecimal.ONE)
        assertTrue(d("0.0005") in ExactDecimal.ZERO..ExactDecimal.ONE)
    }
}
