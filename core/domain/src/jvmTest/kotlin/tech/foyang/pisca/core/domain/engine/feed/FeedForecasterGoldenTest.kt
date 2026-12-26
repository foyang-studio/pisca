package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.coroutines.runBlocking
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.model.feed.OrderTiming
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.PackLoader
import tech.foyang.pisca.core.packs.rules.OrderTimingReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * G6.2, G6.2b et G6.3 (golden-tests.md), repris à l'identique. Date du jour injectée : 2026-12-09. Stock de 21 kg
 * de 6 mm ; consommation de 4,4 kg aujourd'hui à 4,9 kg dans 10 jours, en ligne droite (50 g de plus par jour),
 * jusqu'au 22 décembre. G6.2 se lit le soir : il ne reste rien à servir aujourd'hui.
 */
class FeedForecasterGoldenTest {
    private val today = LocalDate(2026, 12, 9)
    private val plan = (0..13).map { d -> PlannedFeed(today.plus(d, DateTimeUnit.DAY), "6", 4_400L + 50L * d) }
    private val stock = mapOf("6" to 21_000L)
    private val bag = mapOf("6" to 15_000L)
    private val nothingLeftToday = mapOf("6" to 0L)
    private val short = FeedForecaster(OrderTiming(2, 1))

    @Test
    fun `G6_2 - rupture le 14, commande avant le 11, 62 kg de besoin, 3 sacs de 15 kg`() {
        val forecast =
            FeedForecaster(
                OrderTiming(supplierLeadDays = 2, safetyDays = 1),
            ).forecast(today, plan, nothingLeftToday, stock, bag).single()
        assertEquals(LocalDate(2026, 12, 14), forecast.ruptureOn)
        assertEquals(LocalDate(2026, 12, 11), forecast.orderBy)
        assertEquals(false, forecast.orderNow)
        // Du 10 au 22 décembre : 13 × 4 400 + 50 × (1 + … + 13) = 61 750 g, « 62 kg ».
        assertEquals(61_750, forecast.needG)
        assertEquals(40_750, forecast.missingG)
        assertEquals(3, forecast.bags)
    }

    @Test
    fun `G6_2 le matin - les 4,4 kg du jour comptent, rupture le 13, 66 kg de besoin`() {
        val forecast = short.forecast(today, plan, mapOf("6" to 4_400L), stock, bag).single()
        assertEquals(LocalDate(2026, 12, 13), forecast.ruptureOn)
        assertEquals(LocalDate(2026, 12, 10), forecast.orderBy)
        assertEquals(66_150, forecast.needG)
        assertEquals(45_150, forecast.missingG)
        assertEquals(4, forecast.bags)
    }

    @Test
    fun `un reste du jour plus grand que le stock - rupture aujourd'hui, commande aujourd'hui`() {
        val forecast = short.forecast(today, emptyList(), mapOf("4.5" to 2_000L), mapOf("4.5" to 1_500L), mapOf("4.5" to 15_000L)).single()
        assertEquals(today, forecast.ruptureOn)
        assertTrue(forecast.orderNow)
        assertEquals(1, forecast.bags)
    }

    @Test
    fun `G6_2b - avec les valeurs du pack de règles, date limite le 5, déjà passée - commande aujourd'hui`() {
        val packs = "core/packs/src/commonMain/composeResources/files/packs"
        val loader = PackLoader { path -> (File("../../$packs/$path").takeIf { it.exists() } ?: File("$packs/$path")).readBytes() }
        val timing = OrderTimingReader.read(runBlocking { loader.load(EmbeddedPacks.RULES_ADVISOR) })
        assertEquals(OrderTiming(supplierLeadDays = 2, safetyDays = 7), timing)
        val forecast = FeedForecaster(timing).forecast(today, plan, nothingLeftToday, stock, bag).single()
        assertEquals(LocalDate(2026, 12, 5), forecast.orderBy)
        assertTrue(forecast.orderNow)
    }

    @Test
    fun `G6_3 - arrondi supérieur à chaque granulé`() {
        val twoPellets =
            listOf(
                PlannedFeed(today.plus(1, DateTimeUnit.DAY), "4.5", 15_001),
                PlannedFeed(today.plus(1, DateTimeUnit.DAY), "6", 15_000),
                PlannedFeed(today.plus(2, DateTimeUnit.DAY), "6", 15_000),
            )
        val forecast =
            FeedForecaster(OrderTiming(2, 1)).forecast(
                today,
                twoPellets,
                nothingLeftToday,
                emptyMap(),
                mapOf(
                    "4.5" to 15_000L,
                    "6" to 15_000L,
                ),
            )
        assertEquals(listOf("4.5" to 2L, "6" to 2L), forecast.map { it.pelletMm to it.bags })
        assertEquals(listOf(today.plus(1, DateTimeUnit.DAY), today.plus(1, DateTimeUnit.DAY)), forecast.map { it.ruptureOn })
    }

    @Test
    fun `un stock qui couvre le plan - ni sac, ni rupture, ni date limite, et un granulé en stock hors du plan est listé`() {
        val forecast =
            FeedForecaster(
                OrderTiming(2, 7),
            ).forecast(today, plan, nothingLeftToday, mapOf("6" to 70_000L, "3" to 5_000L), emptyMap())
        val six = forecast.first { it.pelletMm == "6" }
        assertEquals(0, six.bags)
        assertEquals(0, six.missingG)
        assertNull(six.ruptureOn)
        assertNull(six.orderBy)
        assertEquals(false, six.orderNow)
        assertEquals(0, forecast.first { it.pelletMm == "3" }.needG)
    }

    @Test
    fun `un manque sans poids de sac, un stock négatif ou un sac vide sont refusés`() {
        assertFailsWith<IllegalArgumentException> { short.forecast(today, plan, nothingLeftToday, stock, emptyMap()) }
        assertFailsWith<IllegalArgumentException> { short.forecast(today, plan, nothingLeftToday, mapOf("6" to -1L), bag) }
        assertFailsWith<IllegalArgumentException> { short.forecast(today, plan, nothingLeftToday, stock, mapOf("6" to 0L)) }
        assertFailsWith<IllegalArgumentException> { short.forecast(today, plan, mapOf("6" to -1L), stock, bag) }
        assertFailsWith<IllegalArgumentException> { PlannedFeed(today, "6", -1) }
        assertFailsWith<IllegalArgumentException> { OrderTiming(-1, 0) }
        assertFailsWith<IllegalArgumentException> { OrderTiming(0, -1) }
    }
}
