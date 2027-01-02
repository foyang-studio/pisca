package tech.foyang.pisca.feature.stocking

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.ui.input.HalfUnitEntry
import tech.foyang.pisca.core.ui.input.KilogramEntry
import tech.foyang.pisca.core.ui.input.WholeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Ce qui se tape dans un champ, et ce que l'app en garde. */
class EntryFormatTest {
    @Test
    fun `un champ vide n'est pas un zero`() {
        assertNull(WholeEntry.read(""))
        assertEquals(0, WholeEntry.read("0"))
        assertEquals("", WholeEntry.write(null))
        assertEquals("1234", WholeEntry.clean("1 234 F"))
        assertEquals(9, WholeEntry.clean("12345678901").length)
        assertNull(KilogramEntry.read(""))
        assertNull(KilogramEntry.read(","))
        assertEquals("", KilogramEntry.write(null))
    }

    @Test
    fun `des kilos s'ecrivent avec une virgule ou un point, au gramme pres`() {
        val read = mapOf("25" to 25_000L, "25," to 25_000L, "25,5" to 25_500L, "0,235" to 235L, ",5" to 500L, "1,24" to 1_240L)
        assertEquals(read, read.mapValues { KilogramEntry.read(it.key) })
        assertEquals("25,5", KilogramEntry.clean("25.5 kg"))
        assertEquals("1,234", KilogramEntry.clean("1,2,3,4,5"))
        assertEquals("123456", KilogramEntry.clean("1234567"))
        listOf(25_000L to "25", 25_500L to "25,5", 235L to "0,235", 100_000L to "100", 0L to "0").forEach { (grams, text) ->
            assertEquals(text, KilogramEntry.write(grams))
            assertEquals(grams, KilogramEntry.read(text))
        }
    }

    @Test
    fun `une mesure s'ecrit a la demie, et rien entre deux demies`() {
        assertEquals(
            listOf("11,5", "6,5", "6", "12"),
            listOf("11.5 bols", "6,75", "6", "12").map(HalfUnitEntry::clean).map {
                it.removeSuffix(",")
            },
        )
        listOf(0L to "0", 1L to "0,5", 11L to "5,5", 12L to "6").forEach { (halves, text) ->
            assertEquals(text, HalfUnitEntry.write(halves))
            assertEquals(halves, HalfUnitEntry.read(text))
        }
        assertNull(HalfUnitEntry.read(","))
        assertEquals("", HalfUnitEntry.write(null))
    }

    @Test
    fun `un poids total estime s'ecrit au kilo des dix kilos`() {
        assertEquals(listOf(9_999L, 10_000L, 143_000L, 144_000L), listOf(9_999L, 10_000L, 143_499L, 143_500L).map(::readable))
    }

    @Test
    fun `une date passe par le calendrier sans changer de jour`() {
        listOf(LocalDate(2026, 7, 20), LocalDate(1969, 12, 31), LocalDate(2028, 2, 29)).forEach { assertEquals(it, dateOf(it.millis())) }
        assertEquals(LocalDate(1969, 12, 31), dateOf(-1))
    }
}
