package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.audrey
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.calculated
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.calculatedMeals
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.day
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.grams
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.planned
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.planner
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.request
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.satietyDay
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.species
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.today
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** G12.1 à G12.9, puis G12.12 à G12.16 de `golden-tests.md`, sur le SpeciesPack réel. */
class MealPlanGoldenTest {
    private val morning = LocalTime(8, 0)
    private val evening = LocalTime(17, 30)

    @Test
    fun `G12_1 - ration calculée, deux repas de 2 093 g`() {
        val plan = planner.plan(request(calculated))
        assertEquals(
            listOf(
                planned(morning, 2_093, 2_093, MealBasis.CalculatedRation),
                planned(evening, 2_093, 2_093, MealBasis.CalculatedRation),
            ),
            plan.meals,
        )
        assertEquals(Reading.Known("6"), plan.pelletMm)
        assertEquals(Reading.Known(4_185L), plan.referenceG)
        assertEquals(emptySet(), plan.signals)
        assertEquals(species.packVersion, plan.packVersion)
    }

    @Test
    fun `G12_2 - sans relevé, 26 °C supposés, 1 890 g par repas`() {
        val plan = planner.plan(request(calculated).copy(measuredWaterTempC = null))
        assertEquals(listOf(1_890L, 1_890L), plan.grams())
        assertEquals(Reading.Known(3_780L), plan.referenceG)
        assertEquals(setOf(MealPlanSignal.AssumedTemperature), plan.signals)
    }

    @Test
    fun `G12_3 - à satiété sans historique, les horaires d'Audrey et la référence à ajuster`() {
        val plan = planner.plan(request(audrey))
        assertEquals(
            listOf(7, 11, 15, 19).map { planned(LocalTime(it, 0), 1_046, 1_046, MealBasis.ReferenceToAdjust) },
            plan.meals,
        )
    }

    @Test
    fun `G12_4 - à satiété, la quantité du même repas la veille`() {
        val plan = planner.plan(request(audrey, satietyDay(day(-1))))
        assertEquals(listOf(2_070L, 1_980L, 2_160L, 1_890L), plan.grams())
        assertEquals(setOf<MealBasis>(MealBasis.SameMeal(day(-1))), plan.meals.map { it.basis }.toSet())
        assertEquals(Reading.Known(4_185L), plan.referenceG)
    }

    @Test
    fun `G12_5 - une demi-boîte de plus ou de moins, jamais sous zéro`() {
        val adjustment = SatietyAdjustment(species.meals)
        assertEquals(2_160, adjustment.adjust(2_070, 180.0, 1))
        assertEquals(1_980, adjustment.adjust(2_070, 180.0, -1))
        assertEquals(0, adjustment.adjust(2_070, 180.0, -100))
    }

    @Test
    fun `G12_6 - l'appétit monte de 10 pour cent tous les deux repas vite mangés, baisse au premier reste, dans ses bornes`() {
        fun perMeal(vararg appetites: Appetite?) = planner.plan(request(calculated, calculatedMeals(*appetites))).grams().first()
        val fast = Appetite.AteFast
        assertEquals(2_093, perMeal(fast))
        assertEquals(2_302, perMeal(fast, fast))
        assertEquals(2_302, perMeal(fast, fast, fast))
        assertEquals(2_511, perMeal(fast, fast, fast, fast))
        assertEquals(1_883, perMeal(Appetite.Leftover))
        assertEquals(1_046, perMeal(*Array(10) { Appetite.Leftover }))
    }

    @Test
    fun `G12_7 - n'a pas mangé, la moitié le lendemain seulement`() {
        val refused = calculatedMeals(Appetite.Refused)
        val nextDay = planner.plan(request(calculated, refused))
        assertEquals(listOf(1_046L, 1_046L), nextDay.grams())
        assertEquals(setOf(MealPlanSignal.ReducedAfterRefusal), nextDay.signals)
        assertEquals(listOf(2_093L, 2_093L), planner.plan(request(calculated, refused, date = day(1))).grams())

        val satiety = satietyDay(day(-2)) + satietyDay(day(-1), refusedAtHour = 15)
        assertEquals(1_035, planner.plan(request(audrey, satiety)).grams().first())
        // Le jour réduit a été donné tel quel ; le surlendemain repart du dernier jour plein.
        val halved = satietyDay(today, quantities = listOf(7 to 1_035L, 11 to 990L, 15 to 1_080L, 19 to 945L))
        val after = planner.plan(request(audrey, satiety + halved, date = day(1)))
        assertEquals(listOf(2_070L, 1_980L, 2_160L, 1_890L), after.grams())
        assertEquals(MealBasis.SameMeal(day(-2)), after.meals.first().basis)
    }

    @Test
    fun `G12_8 - mode économie, 1 570 g par repas, 7 324 g et 9 521 F épargnés par semaine`() {
        val economy = calculated.copy(pace = FeedingPace.Economy)
        assertEquals(listOf(1_570L, 1_570L), planner.plan(request(economy)).grams())
        val reference =
            RationEngine(
                species.ration,
                species.packVersion,
            ).recommend(238, 600.0, 28.0, FeedingPace.Normal, RationTable.Blended)
        val price = Money(1_300, CurrencyCode.XAF)
        assertEquals(
            FeedSaving(7_324, Money(9_521, CurrencyCode.XAF)),
            EconomySaving(species).perWeek(reference, emptyList(), price),
        )
    }

    @Test
    fun `G12_9 - pêche le 12 à 8 h, ou le 12 sans heure`() {
        fun meals(
            offset: Int,
            harvest: PlannedHarvest,
        ) = planner.plan(request(calculated, harvests = listOf(harvest), date = day(offset))).grams()

        val atEight = PlannedHarvest(day(3), morning)
        assertEquals(listOf(2_093L, 2_093L), meals(1, atEight))
        assertEquals(listOf(2_093L, 0L), meals(2, atEight))
        assertEquals(listOf(0L, 2_093L), meals(3, atEight))
        val someTime = PlannedHarvest(day(3))
        assertEquals(listOf(2_093L, 2_093L), meals(1, someTime))
        assertEquals(listOf(0L, 0L), meals(2, someTime))
        assertEquals(listOf(0L, 0L), meals(3, someTime))
        assertEquals(listOf(2_093L, 2_093L), meals(4, someTime))
    }

    private val habit = listOf(2_070L, 1_980L, 2_160L, 1_890L)

    @Test
    fun `G12_12 - un jour ou un repas non saisi, l'habitude vient du dernier jour où ce repas a été donné`() {
        val blankDay = planner.plan(request(audrey, satietyDay(day(-2))))
        assertEquals(habit, blankDay.grams())
        assertEquals(MealBasis.SameMeal(day(-2)), blankDay.meals.first().basis)

        val withoutMorning = satietyDay(day(-1), quantities = listOf(11 to 2_000L, 15 to 2_100L, 19 to 1_900L))
        val plan = planner.plan(request(audrey, satietyDay(day(-2)) + withoutMorning))
        assertEquals(listOf(2_070L, 2_000L, 2_100L, 1_900L), plan.grams())
        assertEquals(listOf(-2, -1, -1, -1).map { MealBasis.SameMeal(day(it)) }, plan.meals.map { it.basis })
    }

    @Test
    fun `G12_13 - un horaire déplacé garde l'habitude du repas de même rang`() {
        val moved = audrey.copy(times = listOf(LocalTime(7, 30)) + audrey.times.drop(1))
        assertEquals(habit, planner.plan(request(moved, satietyDay(day(-1)))).grams())
    }

    @Test
    fun `G12_14 - refus au premier repas puis plus rien, la moitié de l'avant-veille et retour au plein`() {
        val refused = satietyDay(day(-2)) + satietyDay(day(-1), refusedAtHour = 7, quantities = listOf(7 to 500L))
        val halved = planner.plan(request(audrey, refused)).grams()
        assertEquals(listOf(1_035L, 990L, 1_080L, 945L), halved)
        val given = satietyDay(today, quantities = listOf(7, 11, 15, 19).zip(halved))
        assertEquals(habit, planner.plan(request(audrey, refused + given, date = day(1))).grams())
    }

    @Test
    fun `G12_15 - sept jours en arrière, encore l'habitude, huit jours, la référence`() {
        assertEquals(habit, planner.plan(request(audrey, satietyDay(day(-7)))).grams())
        val tooOld = planner.plan(request(audrey, satietyDay(day(-8))))
        assertEquals(List(4) { planned(audrey.times[it], 1_046, 1_046, MealBasis.ReferenceToAdjust) }, tooOld.meals)
    }

    @Test
    fun `G12_16 - une pêche prévue efface l'habitude d'avant elle`() {
        val plan = planner.plan(request(audrey, satietyDay(day(-2)), listOf(PlannedHarvest(day(-1)))))
        assertEquals(List(4) { 1_046L }, plan.grams())
        assertEquals(MealBasis.ReferenceToAdjust, plan.meals.first().basis)
    }
}
