package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.audrey
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.calculated
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.day
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.grams
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.planner
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.request
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.species
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.today
import tech.foyang.pisca.core.domain.engine.ration.RationWarning
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.feed.OverReferenceParameters
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

class FreeChoiceTest {
    private val bowl = "bol"
    private val noon = LocalDateTime(today, LocalTime(12, 0))

    private fun bowls(halves: Long) = FeedQuantity.Units(halves, bowl)

    @Test
    fun `sans poids moyen, l'eau alerte encore et les heures du préréglage servent`() {
        val plan = planner.plan(request(calculated).copy(fishCount = null, weightG = null, measuredWaterTempC = 34.0))
        assertEquals(setOf(RationWarning.TemperatureAboveTable), plan.warnings)
        assertEquals(species.meals.defaultPreset.times, plan.meals.map { it.time })
        assertEquals(Reading.unknown(Missing.FishCount, Missing.MeanWeight), plan.referenceG)
    }

    @Test
    fun `une pêche prévue met à zéro même sans effectif, un bac vide n'a aucun repas même sans poids`() {
        val fasting = planner.plan(request(audrey, harvests = listOf(PlannedHarvest(today))).copy(fishCount = null))
        assertEquals(List(4) { 0L }, fasting.grams())
        assertEquals(emptyList(), planner.plan(request(audrey).copy(fishCount = 0, weightG = null)).meals)
    }

    @Test
    fun `une habitude en unités se propose en unités`() {
        val meal = FedMeal(day(-1), LocalTime(7, 0), MealSlot(1, 4), bowls(5), FeedingMode.Satiety)
        val first = planner.plan(request(audrey, listOf(meal))).meals.first()
        assertEquals(Reading.Known(bowls(5)), first.quantity)
        assertEquals(MealBasis.SameMeal(day(-1)), first.basis)
    }

    @Test
    fun `chaque heure garde sa propre quantité, et une demi-unité ne tombe jamais sous zéro`() {
        val mixed = listOf(bowls(4), bowls(3), FeedQuantity.Grams(900), bowls(2))
        val plan = planner.plan(request(audrey.copy(mode = FeedingMode.OwnQuantities, ownQuantities = mixed)))
        assertEquals(mixed.map { Reading.Known(it) }, plan.meals.map { it.quantity })
        val adjustment = SatietyAdjustment(species.meals)
        assertEquals(bowls(5), adjustment.adjust(bowls(4), 1))
        assertEquals(bowls(0), adjustment.adjust(bowls(1), -2))
    }

    @Test
    fun `changer de méthode garde les réglages des autres`() {
        val percent = audrey.copy(mode = FeedingMode.OwnPercent, ownPct = 3.0)
        assertEquals(3.0, percent.copy(mode = FeedingMode.Satiety).ownPct)
    }

    @Test
    fun `le poids propre à l'aliment passe avant le poids général, le plus récent avant l'ancien`() {
        val weights =
            UnitWeights(
                listOf(
                    UnitWeight(bowl, 200, LocalDateTime(day(-1), LocalTime(8, 0))),
                    UnitWeight(bowl, 100, LocalDateTime(day(-5), LocalTime(8, 0))),
                    UnitWeight(bowl, 300, LocalDateTime(day(-9), LocalTime(8, 0)), feedId = "6mm"),
                    UnitWeight("seau", 900, LocalDateTime(day(-1), LocalTime(8, 0))),
                ),
            )
        assertEquals(Reading.Known(200L), weights.grams(bowls(2), noon))
        assertEquals(Reading.Known(300L), weights.grams(bowls(2), noon, "6mm"))
        assertEquals(Reading.Known(200L), weights.grams(bowls(2), noon, "2mm"))
        assertEquals(Reading.Known(100L), weights.grams(bowls(2), LocalDateTime(day(-3), LocalTime(8, 0))))
        // Un poids réservé à un aliment ne vaut pas pour un repas dont l'aliment n'est pas dit.
        assertEquals(Reading.unknown(Missing.UnitWeight), weights.grams(bowls(2), LocalDateTime(day(-7), LocalTime(8, 0))))
        assertEquals(Reading.Known(777L), weights.grams(FeedQuantity.Grams(777), noon))
    }

    @Test
    fun `à la même date d'effet, le dernier poids enregistré corrige le premier`() {
        val typo = UnitWeight(bowl, 1_800, noon)
        assertEquals(Reading.Known(180L), UnitWeights(listOf(typo, typo.copy(fullG = 180))).grams(bowls(2), noon))
    }

    private val price = Money(1_300, CurrencyCode.XAF)
    private val proposed = OverReferenceParameters(checkNotNull(ExactDecimal.parse("25")), 3, 7)

    private fun fed(
        offset: Int,
        givenG: Reading<Long> = Reading.Known(5_232),
        referenceG: Reading<Long> = Reading.Known(4_185),
    ) = DailyFeed(day(offset), FeedingMode.OwnPercent, givenG, referenceG)

    private fun evaluate(
        days: List<DailyFeed>,
        settings: OverReferenceSettings = OverReferenceSettings(),
    ) = OverReferenceRule(proposed, settings).evaluate(today, days, price)

    @Test
    fun `A11 - trois jours sûrs suffisent malgré un jour inconnu, qui sort de l'écart`() {
        val today = fed(0, referenceG = Reading.unknown(Missing.FishCount))
        val reading = evaluate((-3..-1).map { fed(it) } + today) as OverReferenceReading.Known
        assertTrue(reading.value.triggered)
        assertEquals(3 * 5_232, reading.value.givenG)
    }

    @Test
    fun `A11 - aujourd'hui seul sans effectif ni poids d'unité, inconnue et non pas tout va bien`() {
        val today = fed(0, Reading.unknown(Missing.UnitWeight), Reading.unknown(Missing.FishCount, Missing.MeanWeight))
        assertEquals(OverReferenceReading.Unknown(Missing.entries.toSet()), evaluate(listOf(today)))
    }

    @Test
    fun `A11 - un jour inconnu plus vieux que la règle ne la rend pas inconnue`() {
        val old = fed(-4, Reading.unknown(Missing.UnitWeight))
        val reading = evaluate(listOf(old, fed(-1, Reading.Known(4_185)))) as OverReferenceReading.Known
        assertFalse(reading.value.triggered)
        assertEquals(4_185, reading.value.givenG)
    }

    @Test
    fun `A11 - le nombre de jours se règle, même au-delà de la fenêtre proposée`() {
        fun triggered(
            days: Int,
            setting: Int,
        ) = (evaluate((-days..-1).map { fed(it) }, OverReferenceSettings(consecutiveDays = setting)) as OverReferenceReading.Known)
            .value.triggered
        assertTrue(triggered(1, 1))
        assertFalse(triggered(9, 10))
        assertTrue(triggered(10, 10))
    }

    @Test
    fun `je ne sais pas - les questions viennent dans l'ordre, rien ne suit un oui`() {
        val advisor = MethodAdvisor(species.meals)
        assertEquals(AdviceStep.Ask(AdviceQuestion.WatchesThemEat), advisor.next(emptyList()))
        assertEquals(AdviceStep.Ask(AdviceQuestion.KnowsTheirNumber), advisor.next(listOf(false)))
        assertEquals(AdviceStep.Ask(AdviceQuestion.GivesTheSameQuantity), advisor.next(listOf(false, false)))
        assertFailsWith<IllegalArgumentException> { advisor.next(listOf(true, false)) }
        assertFailsWith<IllegalArgumentException> { advisor.next(List(4) { false }) }
    }

    @Test
    fun `les réglages incohérents sont refusés`() {
        val six = LocalTime(6, 0)
        assertFailsWith<IllegalArgumentException> { audrey.copy(mode = FeedingMode.OwnPercent) }
        assertFailsWith<IllegalArgumentException> { audrey.copy(ownPct = 0.0) }
        assertFailsWith<IllegalArgumentException> { audrey.copy(ownPct = 100.1) }
        assertFailsWith<IllegalArgumentException> { TankFeeding(FeedingMode.OwnQuantities) }
        assertFailsWith<IllegalArgumentException> { audrey.copy(mode = FeedingMode.OwnQuantities, ownQuantities = listOf(bowls(1))) }
        assertFailsWith<IllegalArgumentException> { FeedQuantity.Grams(-1) }
        assertFailsWith<IllegalArgumentException> { bowls(-1) }
        assertFailsWith<IllegalArgumentException> { FedMeal(today, six, MealSlot(1, 1), bowls(0), FeedingMode.Satiety) }
        assertFailsWith<IllegalArgumentException> { UnitWeight(bowl, 0, noon) }
        assertFailsWith<IllegalArgumentException> { MealTimes.every(six, 59.seconds, noon.time) }
        assertFailsWith<IllegalArgumentException> { MealTimes.every(noon.time, 1.hours, six) }
        assertEquals(listOf(six), MealTimes.every(six, 1.hours, six))
        assertFailsWith<IllegalArgumentException> { Reading.Unknown(emptySet()) }
        assertFailsWith<IllegalArgumentException> { evaluate(emptyList(), OverReferenceSettings(consecutiveDays = 0)) }
        assertNull(Reading.unknown(Missing.UnitWeight).valueOrNull)
    }
}
