package tech.foyang.pisca.core.ui.format

import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PiscaNumbersTest {
    private val xaf = MoneyNotation(symbol = "F", minorUnits = 0, spokenName = "francs CFA")

    @Test
    fun `les milliers sont séparés par une espace fine insécable`() {
        assertEquals("194 000", PiscaNumbers.group(194_000))
        assertEquals("1 234 567", PiscaNumbers.group(1_234_567))
        assertEquals("999", PiscaNumbers.group(999))
        assertEquals("0", PiscaNumbers.group(0))
    }

    @Test
    fun `un nombre négatif prend le vrai signe moins`() {
        assertEquals("−12 300", PiscaNumbers.group(-12_300))
        assertEquals("−9 223 372 036 854 775 808", PiscaNumbers.group(Long.MIN_VALUE))
    }

    @Test
    fun `les décimales sont toutes écrites, jamais arrondies`() {
        assertEquals("1 234,56", PiscaNumbers.decimal(123_456, 2))
        assertEquals("0,05", PiscaNumbers.decimal(5, 2))
        assertEquals("−0,50", PiscaNumbers.decimal(-50, 2))
        assertFailsWith<IllegalArgumentException> { PiscaNumbers.decimal(1, -1) }
    }

    @Test
    fun `un montant en francs CFA s'écrit avec une espace insécable avant le symbole`() {
        assertEquals("194 000 F", MoneyFormatter.format(Money(194_000, CurrencyCode.XAF), xaf))
        assertEquals("−12 300 F", MoneyFormatter.format(Money(-12_300, CurrencyCode.XAF), xaf))
    }

    @Test
    fun `la lecture donne les chiffres seuls, sans séparateur ni signe`() {
        assertEquals("194000", MoneyFormatter.spokenDigits(Money(194_000, CurrencyCode.XAF), xaf))
        assertEquals("12300", MoneyFormatter.spokenDigits(Money(-12_300, CurrencyCode.XAF), xaf))
        assertEquals("12,05", PiscaNumbers.spoken(1_205, 2))
    }
}
