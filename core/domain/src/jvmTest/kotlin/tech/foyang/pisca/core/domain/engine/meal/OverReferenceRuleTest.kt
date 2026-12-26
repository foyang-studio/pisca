package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.day
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.today
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.PackLoader
import tech.foyang.pisca.core.packs.rules.OverReferenceReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La règle A11 : G12.10 et G12.11, sur le pack de règles réel. */
class OverReferenceRuleTest {
    private val packs = "core/packs/src/commonMain/composeResources/files/packs"
    private val loader = PackLoader { path -> (File("../../$packs/$path").takeIf { it.exists() } ?: File("$packs/$path")).readBytes() }
    private val rule = OverReferenceRule(OverReferenceReader.read(runBlocking { loader.load(EmbeddedPacks.RULES_ADVISOR) }))

    private fun fed(
        offset: Int,
        givenG: Long,
        referenceG: Long = 4_185,
        mode: FeedingMode = FeedingMode.Satiety,
    ) = DailyFeed(day(offset), mode, Reading.Known(givenG), Reading.Known(referenceG))

    private fun evaluate(vararg days: DailyFeed) =
        (rule.evaluate(today, days.toList(), Money(1_300, CurrencyCode.XAF)) as OverReferenceReading.Known).value

    @Test
    fun `G12_10 - plus de 25 pour cent, trois jours de suite, strictement`() {
        assertTrue(evaluate(fed(-2, 5_232), fed(-1, 5_232), fed(0, 5_232)).triggered)
        assertFalse(evaluate(fed(-2, 5_231), fed(-1, 5_231), fed(0, 5_231)).triggered)
        assertFalse(evaluate(fed(-1, 5_232), fed(0, 5_232)).triggered)
        assertFalse(evaluate(fed(-2, 5_000, 4_000), fed(-1, 5_000, 4_000), fed(0, 5_000, 4_000)).triggered)
    }

    @Test
    fun `G12_11 - l'écart sur sept jours et son enjeu`() {
        val calm = (-7..-4).map { fed(it, 4_185) }
        val over = (-3..-1).map { fed(it, 5_232) }
        // Le jour d'avant la fenêtre n'entre pas dans l'écart.
        val reading = evaluate(*(calm + over + fed(-8, 9_000)).toTypedArray())
        assertEquals(OverReference(day(-1), 32_436, 29_295, 3, true, Money(4_083, CurrencyCode.XAF)), reading)
        assertEquals(3_141, reading.gapG)
    }

    @Test
    fun `le premier repas d'aujourd'hui n'éteint pas la carte et n'entre pas dans l'écart`() {
        val reading = evaluate(fed(-3, 5_232), fed(-2, 5_232), fed(-1, 5_232), fed(0, 2_000))
        assertTrue(reading.triggered)
        assertEquals(day(-1), reading.until)
        assertEquals(3 * 5_232, reading.givenG)
    }

    @Test
    fun `un jour sans saisie, normal ou en ration calculée coupe la suite`() {
        assertEquals(2, evaluate(fed(-3, 5_232), fed(-1, 5_232), fed(0, 5_232)).consecutiveDays)
        assertEquals(1, evaluate(fed(-2, 5_232), fed(-1, 4_185), fed(0, 5_232)).consecutiveDays)
        val mixed = evaluate(fed(-3, 5_232), fed(-2, 5_232, mode = FeedingMode.Calculated), fed(-1, 5_232), fed(0, 5_232))
        assertEquals(2, mixed.consecutiveDays)
        assertEquals(3 * 5_232, mixed.givenG)
    }

    @Test
    fun `sous la référence, l'écart est négatif et l'enjeu nul, et sans aucun jour, rien`() {
        val under = evaluate(fed(-1, 3_000))
        assertEquals(-1_185, under.gapG)
        assertEquals(Money(0, CurrencyCode.XAF), under.stake)
        assertEquals(0, evaluate().consecutiveDays)
    }

    @Test
    fun `une référence nulle est dépassée dès le premier gramme`() {
        assertEquals(1, evaluate(fed(0, 1, 0)).consecutiveDays)
        assertEquals(0, evaluate(fed(0, 0, 0)).consecutiveDays)
    }

    @Test
    fun `un total négatif ou deux totaux pour un jour sont refusés`() {
        assertFailsWith<IllegalArgumentException> { fed(0, -1) }
        assertFailsWith<IllegalArgumentException> { fed(0, 1, -1) }
        assertFailsWith<IllegalArgumentException> { evaluate(fed(0, 1), fed(0, 2)) }
    }
}
