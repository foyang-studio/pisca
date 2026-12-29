package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.audrey
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.calculated
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.calculatedMeals
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.day
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.grams
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.planner
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.request
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.satietyDay
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.species
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.today
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.engine.ration.RationWarning
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MealPlannerTest {
    private val fast = Appetite.AteFast

    @Test
    fun `un bac vide n'a aucun repas, même avec un historique`() {
        val plan = planner.plan(request(audrey, satietyDay(day(-1))).copy(fishCount = 0))
        assertEquals(emptyList(), plan.meals)
        assertEquals(Reading.Known(0L), plan.referenceG)
    }

    @Test
    fun `la température de la ferme passe avant celle du pack, le relevé avant les deux, et les alertes suivent`() {
        val assumed = planner.plan(request(calculated).copy(measuredWaterTempC = null, farmWaterTempC = 28.0))
        assertEquals(Reading.Known(4_185L), assumed.referenceG)
        assertEquals(setOf(MealPlanSignal.AssumedTemperature), assumed.signals)
        val hot = planner.plan(request(calculated).copy(measuredWaterTempC = 34.0, farmWaterTempC = 28.0))
        assertEquals(setOf(RationWarning.TemperatureAboveTable), hot.warnings)
    }

    @Test
    fun `les heures choisies tiennent quand le poids change, celles du pack suivent le poids`() {
        val chosen = calculated.copy(times = listOf(LocalTime(6, 30), LocalTime(18, 0)))
        assertEquals(chosen.times, planner.plan(request(chosen).copy(weightG = 850.0)).meals.map { it.time })
        val proposed = planner.plan(request(calculated).copy(weightG = 850.0))
        assertEquals(listOf(LocalTime(8, 0)), proposed.meals.map { it.time })
    }

    @Test
    fun `à satiété, un repas jamais donné prend la référence, les autres leur quantité`() {
        val partial = satietyDay(day(-1), quantities = listOf(7 to 2_070L))
        val meals = planner.plan(request(audrey, partial)).meals
        assertEquals(listOf(2_070L, 1_046L, 1_046L, 1_046L), meals.map { it.grams() })
        assertEquals(MealBasis.ReferenceToAdjust, meals[1].basis)
    }

    @Test
    fun `deux refus deux jours de suite gardent la moitié du dernier jour plein, pas le quart`() {
        val history =
            satietyDay(day(-3)) +
                satietyDay(day(-2), refusedAtHour = 7, quantities = listOf(7 to 700L)) +
                satietyDay(day(-1), refusedAtHour = 11, quantities = listOf(7 to 1_035L, 11 to 990L))
        val plan = planner.plan(request(audrey, history))
        assertEquals(listOf(1_035L, 990L, 1_080L, 945L), plan.grams())
        assertEquals(MealBasis.SameMeal(day(-3)), plan.meals.first().basis)
    }

    @Test
    fun `un refus noté aujourd'hui donne la carte, sans réduire les repas du jour`() {
        val plan = planner.plan(request(audrey, satietyDay(day(-1)) + satietyDay(today, 7, listOf(7 to 2_070L))))
        assertEquals(setOf(MealPlanSignal.RefusedToday), plan.signals)
        assertEquals(1_980, plan.grams()[1])
    }

    @Test
    fun `un reste noté ce matin baisse le repas du soir, pas celui du matin`() {
        val leftover =
            FedMeal(today, LocalTime(8, 0), MealSlot(1, 2), FeedQuantity.Grams(2_093), FeedingMode.Calculated, appetite = Appetite.Leftover)
        assertEquals(listOf(2_093L, 1_883L), planner.plan(request(calculated, listOf(leftover))).grams())
    }

    @Test
    fun `l'appétit ne déplace pas la référence, à laquelle A11 compare`() {
        val plan = planner.plan(request(calculated, calculatedMeals(Appetite.Refused, fast, fast)))
        assertEquals(2_302, plan.grams().first())
        assertEquals(Reading.Known(2_093L), plan.meals.first().referenceG)
        assertEquals(Reading.Known(4_185L), plan.referenceG)
    }

    @Test
    fun `un repas déjà donné aujourd'hui n'est pas sa propre habitude`() {
        val history = satietyDay(day(-1)) + satietyDay(today, quantities = listOf(7 to 2_500L))
        assertEquals(2_070, planner.plan(request(audrey, history)).grams().first())
    }

    @Test
    fun `à nombre de repas égal, le rang passe avant l'heure`() {
        val later = audrey.copy(times = listOf(11, 15, 19, 22).map { LocalTime(it, 0) })
        assertEquals(listOf(2_070L, 1_980L, 2_160L, 1_890L), planner.plan(request(later, satietyDay(day(-1)))).grams())
    }

    @Test
    fun `une pêche à venir n'efface pas l'habitude, les repas donnés après une pêche en refont une`() {
        val coming = planner.plan(request(audrey, satietyDay(day(-1)), listOf(PlannedHarvest(day(5)))))
        assertEquals(2_070, coming.grams().first())
        val atTen = PlannedHarvest(day(-1), LocalTime(10, 0))
        val plan = planner.plan(request(audrey, satietyDay(day(-1)), listOf(atTen)))
        assertEquals(listOf(1_046L, 1_980L, 2_160L, 1_890L), plan.grams())
    }

    @Test
    fun `un refus réduit la quantité proposée, pas la référence du repas`() {
        val plan = planner.plan(request(calculated, calculatedMeals(Appetite.Refused)))
        assertEquals(listOf(1_046L to 2_093L, 1_046L to 2_093L), plan.meals.map { it.grams() to it.referenceG.valueOrNull })
        assertEquals(Reading.Known(4_185L), plan.referenceG)
    }

    @Test
    fun `l'économie se compte à l'appétit observé`() {
        val reference =
            RationEngine(
                species.ration,
                species.packVersion,
            ).recommend(238, 600.0, 28.0, FeedingPace.Normal, RationTable.Blended)
        val price = Money(1_300, CurrencyCode.XAF)
        // k = 1,1 contre 0,825 : 4 185,4 × 0,275 × 7. Un reste : 0,9 contre 0,675.
        val hungry = EconomySaving(species).perWeek(reference, calculatedMeals(fast, fast), price)
        assertEquals(FeedSaving(8_057, Money(10_474, CurrencyCode.XAF)), hungry)
        assertEquals(6_592, EconomySaving(species).perWeek(reference, calculatedMeals(Appetite.Leftover), price).grams)
    }

    @Test
    fun `le jeûne l'emporte à satiété aussi, et la reprise repart de la référence`() {
        val harvest = PlannedHarvest(today)
        val fasting = planner.plan(request(audrey, satietyDay(day(-1)), listOf(harvest)))
        assertEquals(List(4) { 0L }, fasting.grams())
        assertEquals(setOf<MealBasis>(MealBasis.Fasting(harvest)), fasting.meals.map { it.basis }.toSet())
        // Après une pêche, l'effectif a changé : la quantité d'avant n'est pas reprise.
        val resumed = planner.plan(request(audrey, satietyDay(day(-1)), listOf(harvest), date = day(1)))
        assertEquals(MealBasis.ReferenceToAdjust, resumed.meals.first().basis)
    }

    @Test
    fun `des réglages et des saisies incohérents sont refusés`() {
        val six = LocalTime(6, 0)
        assertFailsWith<IllegalArgumentException> { TankFeeding(FeedingMode.Satiety) }
        assertFailsWith<IllegalArgumentException> { TankFeeding(FeedingMode.Satiety, times = listOf(six, six)) }
        assertFailsWith<IllegalArgumentException> { calculated.copy(times = listOf(LocalTime(18, 0), six)) }
        assertFailsWith<IllegalArgumentException> { FedMeal(today, six, MealSlot(1, 1), FeedQuantity.Grams(0), FeedingMode.Satiety) }
        assertFailsWith<IllegalArgumentException> { request(audrey, satietyDay(today) + satietyDay(today)) }
        assertFailsWith<IllegalArgumentException> { MealSlot(0, 4) }
        assertFailsWith<IllegalArgumentException> { MealSlot(5, 4) }
        val adjustment = SatietyAdjustment(species.meals)
        assertFailsWith<IllegalArgumentException> { adjustment.adjust(-1, 180.0, 1) }
        assertFailsWith<IllegalArgumentException> { adjustment.adjust(1, 0.0, 1) }
    }

    @Test
    fun `appétit - un repas non noté coupe la suite, à satiété rien ne s'apprend`() {
        val engine = AppetiteEngine(species.ration, species.appetite)

        fun k(history: List<FedMeal>) = engine.coefficient(history, FeedingPace.Normal)
        assertEquals(1.0, k(calculatedMeals(fast, null, fast)))
        assertEquals(1.1, k(calculatedMeals(null, fast, fast).reversed()))
        assertEquals(1.0, k(calculatedMeals(fast, fast, Appetite.Leftover, Appetite.Leftover).map { it.copy(mode = FeedingMode.Satiety) }))
        // Borné à chaque pas : au plafond, un seul reste se voit (1,2 × 0,9).
        assertEquals(1.08, k(calculatedMeals(fast, fast, fast, fast, fast, fast, Appetite.Leftover)), 1e-12)
    }

    @Test
    fun `économie - manger vite n'annule pas le mode, un reste baisse, la borne basse tient`() {
        val engine = AppetiteEngine(species.ration, species.appetite)

        fun k(vararg appetites: Appetite?) =
            engine.coefficient(calculatedMeals(*appetites, pace = FeedingPace.Economy), FeedingPace.Economy)
        assertEquals(0.75, k(fast, fast, fast, fast))
        assertEquals(0.675, k(Appetite.Leftover), 1e-12)
        assertEquals(0.5, k(*Array(10) { Appetite.Leftover }))
    }

    @Test
    fun `une pêche à toute heure laisse un jeûne de 24 à 48 h, pour tous les horaires du pack`() {
        val fasting = HarvestFast(species.harvestFast)
        val schedules = species.meals.defaultTimes.values + species.meals.satietyPresets.map { it.times }
        for (times in schedules) {
            for (minute in 0 until 24 * 60 step 30) {
                val harvest = PlannedHarvest(day(5), LocalTime(minute / 60, minute % 60))
                val served =
                    (0..4).flatMap { d -> times.map { d to it } }.filter { (d, t) ->
                        fasting.holding(at(d, t), listOf(harvest)) ==
                            null
                    }
                val (d, t) = served.last()
                val hours = (5 - d) * 24 + minute / 60.0 - t.toSecondOfDay() / 3_600.0
                assertTrue(hours in 24.0..48.0, "pêche à ${harvest.time}, repas $times : $hours h")
            }
        }
    }

    @Test
    fun `de deux pêches, la plus proche est citée`() {
        val fasting = HarvestFast(species.harvestFast)
        val late = PlannedHarvest(day(1), LocalTime(6, 0))
        val soon = PlannedHarvest(day(1))
        assertEquals(soon, fasting.holding(at(0, LocalTime(19, 0)), listOf(late, soon)))
        assertEquals(late, fasting.holding(at(0, LocalTime(19, 0)), listOf(PlannedHarvest(day(1), LocalTime(9, 0)), late)))
    }

    private fun at(
        offset: Int,
        time: LocalTime,
    ) = kotlinx.datetime.LocalDateTime(day(offset), time)

    @Test
    fun `un repas noté après l'heure du plan, ou un autre jour plus tard, ne change pas l'appétit d'avant`() {
        val refusedLater =
            listOf(today to LocalTime(23, 0), day(1) to LocalTime(8, 0)).map { (date, time) ->
                calculatedMeals(Appetite.Refused).single().copy(date = date, time = time)
            }
        assertEquals(planner.plan(request(calculated)).grams(), planner.plan(request(calculated, history = refusedLater)).grams())
    }
}
