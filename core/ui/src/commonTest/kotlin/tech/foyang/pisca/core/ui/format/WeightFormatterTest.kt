package tech.foyang.pisca.core.ui.format

import kotlin.test.Test
import kotlin.test.assertEquals

class WeightFormatterTest {
    private val notation =
        WeightNotation(
            gramSymbol = "g",
            kilogramSymbol = "kg",
            gram = SpokenUnit("gramme", "grammes"),
            kilogram = SpokenUnit("kilogramme", "kilogrammes"),
            minusWord = "moins",
        )

    @Test
    fun `sous le kilo, le poids s'écrit en grammes, l'unité attachée au nombre`() {
        assertEquals("235\u00A0g", WeightFormatter.format(235, notation))
        assertEquals("0\u00A0g", WeightFormatter.format(0, notation))
        assertEquals("999\u00A0g", WeightFormatter.format(999, notation))
    }

    @Test
    fun `au-delà, en kilos à deux décimales au plus, sans zéro final`() {
        assertEquals("1\u00A0kg", WeightFormatter.format(1_000, notation))
        assertEquals("1,24\u00A0kg", WeightFormatter.format(1_240, notation))
        assertEquals("1,5\u00A0kg", WeightFormatter.format(1_500, notation))
        assertEquals("2\u00A0kg", WeightFormatter.format(2_000, notation))
        assertEquals("1\u202F250\u00A0kg", WeightFormatter.format(1_250_000, notation))
    }

    @Test
    fun `le centième de kilo est arrondi au plus proche, la moitié vers le haut`() {
        assertEquals("1,24\u00A0kg", WeightFormatter.format(1_244, notation))
        assertEquals("1,25\u00A0kg", WeightFormatter.format(1_245, notation))
        assertEquals("2\u00A0kg", WeightFormatter.format(1_999, notation))
    }

    @Test
    fun `un écart négatif garde le vrai signe moins`() {
        assertEquals("\u221212\u00A0g", WeightFormatter.format(-12, notation))
        assertEquals("\u22121,5\u00A0kg", WeightFormatter.format(-1_500, notation))
    }

    @Test
    fun `TalkBack lit les chiffres sans séparateur, avec le nom au bon nombre`() {
        assertEquals("1 gramme", WeightFormatter.spoken(1, notation))
        assertEquals("235 grammes", WeightFormatter.spoken(235, notation))
        assertEquals("1,24 kilogramme", WeightFormatter.spoken(1_240, notation))
        assertEquals("2 kilogrammes", WeightFormatter.spoken(2_000, notation))
        assertEquals("1250 kilogrammes", WeightFormatter.spoken(1_250_000, notation))
    }

    @Test
    fun `un écart négatif se dit par le mot moins, au-dessus comme au-dessous du kilo`() {
        assertEquals("moins 1 gramme", WeightFormatter.spoken(-1, notation))
        assertEquals("moins 12 grammes", WeightFormatter.spoken(-12, notation))
        assertEquals("moins 1,5 kilogramme", WeightFormatter.spoken(-1_500, notation))
        assertEquals("moins 2 kilogrammes", WeightFormatter.spoken(-1_995, notation))
        assertEquals("0 gramme", WeightFormatter.spoken(0, notation))
    }

    @Test
    fun `le pluriel se décide sur la valeur arrondie que TalkBack lit`() {
        assertEquals("1,99 kilogramme", WeightFormatter.spoken(1_994, notation))
        assertEquals("2 kilogrammes", WeightFormatter.spoken(1_995, notation))
        assertEquals("2 kilogrammes", WeightFormatter.spoken(1_999, notation))
        assertEquals("2 kilogrammes", WeightFormatter.spoken(2_000, notation))
        assertEquals("2\u00A0kg", WeightFormatter.format(1_995, notation))
    }

    @Test
    fun `un pourcentage prend l'espace insécable avant le signe`() {
        assertEquals("8\u00A0%", PiscaNumbers.percent(8))
        assertEquals("\u22123\u00A0%", PiscaNumbers.percent(-3))
    }

    @Test
    fun `le jour du cycle s'écrit avec son symbole collé`() {
        assertEquals("J12", CycleDayFormatter.short(12, "J"))
        assertEquals("120", CycleDayFormatter.spokenNumber(120))
        assertEquals("0", CycleDayFormatter.spokenNumber(0))
        kotlin.test.assertFailsWith<IllegalArgumentException> { CycleDayFormatter.spokenNumber(-1) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { CycleDayFormatter.short(-1, "J") }
    }
}
