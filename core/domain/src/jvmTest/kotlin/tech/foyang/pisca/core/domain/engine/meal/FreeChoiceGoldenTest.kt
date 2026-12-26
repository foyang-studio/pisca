package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.Missing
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
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.PackLoader
import tech.foyang.pisca.core.packs.rules.OverReferenceReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

/** G12.17 à G12.30 : le libre choix de l'éleveur (US-29, CA-10.6), sur les packs réels. */
class FreeChoiceGoldenTest {
    private val percent = audrey.copy(mode = FeedingMode.OwnPercent, ownPct = 3.0)
    private val twoBowls = FeedQuantity.Units(4, "bol")
    private val bowls = audrey.copy(mode = FeedingMode.OwnQuantities, ownQuantities = List(4) { twoBowls })
    private val fast = Appetite.AteFast

    private fun hours(vararg hours: Int) = hours.map { LocalTime(it, 0) }

    @Test
    fun `G12_17 - table de terrain seule, ajustée à la température à tous les poids`() {
        val engine = RationEngine(species.ration, species.packVersion)
        assertEquals(3.025, engine.rate(200.0, 28.0, RationTable.Field).pctOfBiomass, 1e-9)
        assertEquals(3.025 * 2.8 / 3.1, engine.rate(200.0, 26.0, RationTable.Field).pctOfBiomass, 1e-9)
        val plan = planner.plan(request(calculated.copy(table = RationTable.Field)))
        assertEquals(Reading.Known(2_737L), plan.referenceG)
    }

    @Test
    fun `G12_18 - première heure, intervalle et dernière heure remplissent la journée`() {
        val seven = LocalTime(7, 0)
        assertEquals(hours(7, 11, 15, 19), MealTimes(species.meals).every(seven, 4.hours, LocalTime(19, 0)))
        assertEquals(hours(7, 11, 15), MealTimes(species.meals).every(seven, 4.hours, LocalTime(18, 0)))
        assertEquals(hours(7, 11, 15, 19, 23), MealTimes(species.meals).every(seven, 4.hours, LocalTime(23, 0)))
    }

    @Test
    fun `G12_19 - ration calculée, divisée par le nombre de repas de l'éleveur`() {
        val plan = planner.plan(request(calculated.copy(times = hours(7, 11, 15, 19))))
        assertEquals(List(4) { 1_046L }, plan.grams())
        assertEquals(MealBasis.CalculatedRation, plan.meals.first().basis)
    }

    @Test
    fun `G12_20 - mon pourcentage, sans appétit ni économie, la moitié après un refus`() {
        assertEquals(List(4) { 1_071L }, planner.plan(request(percent)).grams())
        assertEquals(
            MealBasis.OwnPercentage,
            planner
                .plan(request(percent))
                .meals
                .first()
                .basis,
        )
        val hungry = calculatedMeals(fast, fast, fast, fast)
        assertEquals(List(4) { 1_071L }, planner.plan(request(percent.copy(pace = FeedingPace.Economy), hungry)).grams())
        assertEquals(List(4) { 536L }, planner.plan(request(percent, calculatedMeals(Appetite.Refused))).grams())
    }

    @Test
    fun `G12_21 - mes quantités, en unités et sans effectif`() {
        val unknown = request(bowls).copy(fishCount = null)
        val plan = planner.plan(unknown)
        assertEquals(List(4) { Reading.Known(twoBowls) }, plan.meals.map { it.quantity })
        assertEquals(MealBasis.OwnQuantity, plan.meals.first().basis)
        assertEquals(Reading.unknown(Missing.FishCount), plan.referenceG)
        assertEquals(Reading.unknown(Missing.FishCount), plan.meals.first().referenceG)
        val halved = planner.plan(unknown.copy(history = satietyDay(day(-1), refusedAtHour = 7)))
        assertEquals(Reading.Known(FeedQuantity.Units(2, "bol")), halved.meals.first().quantity)
    }

    @Test
    fun `G12_22 - à satiété sans effectif, l'habitude, sinon un champ vide, jamais zéro`() {
        val fed = planner.plan(request(audrey, satietyDay(day(-1))).copy(fishCount = null))
        assertEquals(listOf(2_070L, 1_980L, 2_160L, 1_890L), fed.grams())
        val first = planner.plan(request(audrey).copy(fishCount = null))
        assertEquals(List(4) { Reading.unknown(Missing.FishCount) }, first.meals.map { it.quantity })
    }

    @Test
    fun `G12_23 - ration calculée et mon pourcentage disent ce qui manque`() {
        for (feeding in listOf(calculated, percent)) {
            val noCount = planner.plan(request(feeding).copy(fishCount = null))
            assertEquals(setOf<Reading<*>>(Reading.unknown(Missing.FishCount)), noCount.meals.map { it.quantity }.toSet())
            assertEquals(Reading.Known("6"), noCount.pelletMm)
            val noWeight = planner.plan(request(feeding).copy(weightG = null))
            assertEquals(setOf<Reading<*>>(Reading.unknown(Missing.MeanWeight)), noWeight.meals.map { it.quantity }.toSet())
            assertEquals(Reading.unknown(Missing.MeanWeight), noWeight.pelletMm)
        }
    }

    @Test
    fun `G12_24 - trois demi-unités de 175 g, et un poids saisi après le repas`() {
        val meal = LocalDateTime(today, LocalTime(7, 0))
        val later = LocalDateTime(day(1), LocalTime(9, 0))
        val three = FeedQuantity.Units(3, "bol")
        assertEquals(Reading.Known(263L), UnitWeights(listOf(UnitWeight("bol", 175, meal))).grams(three, meal))
        assertEquals(Reading.unknown(Missing.UnitWeight), UnitWeights(emptyList()).grams(three, meal))
        assertEquals(Reading.unknown(Missing.UnitWeight), UnitWeights(listOf(UnitWeight("bol", 175, later))).grams(three, meal))
        val applied = UnitWeights(listOf(UnitWeight("bol", 175, later, appliesToPast = true)))
        assertEquals(Reading.Known(263L), applied.grams(three, meal))
    }

    @Test
    fun `G12_25 - A11 vaut pour mes quantités, se règle, se coupe et peut être inconnue`() {
        fun fed(
            offset: Int,
            givenG: Reading<Long>,
        ) = DailyFeed(day(offset), FeedingMode.OwnQuantities, givenG, Reading.Known(4_185))

        fun threeDays(grams: Long) = (-3..-1).map { fed(it, Reading.Known(grams)) }

        fun evaluate(
            days: List<DailyFeed>,
            settings: OverReferenceSettings = OverReferenceSettings(),
        ) = OverReferenceRule(proposed, settings).evaluate(today, days, Money(1_300, CurrencyCode.XAF))

        fun triggered(reading: OverReferenceReading) = (reading as OverReferenceReading.Known).value.triggered

        assertTrue(triggered(evaluate(threeDays(5_232))))
        val thirty = OverReferenceSettings(overReferencePct = checkNotNull(ExactDecimal.parse("30")))
        assertFalse(triggered(evaluate(threeDays(5_440), thirty)))
        assertTrue(triggered(evaluate(threeDays(5_441), thirty)))
        assertEquals(OverReferenceReading.Off, evaluate(threeDays(5_232), OverReferenceSettings(enabled = false)))
        val holed = threeDays(5_232).drop(1) + fed(-3, Reading.unknown(Missing.UnitWeight))
        assertEquals(OverReferenceReading.Unknown(setOf(Missing.UnitWeight)), evaluate(holed))
    }

    @Test
    fun `G12_26 - je ne sais pas, le premier oui décide`() {
        val advisor = MethodAdvisor(species.meals)
        val preset = species.meals.defaultPreset.times

        fun proposed(vararg answers: Boolean) = advisor.next(answers.toList())

        assertEquals(AdviceStep.Propose(FeedingMode.Satiety, AdviceQuestion.WatchesThemEat, preset), proposed(true))
        assertEquals(AdviceStep.Propose(FeedingMode.Calculated, AdviceQuestion.KnowsTheirNumber, emptyList()), proposed(false, true))
        val same = AdviceStep.Propose(FeedingMode.OwnQuantities, AdviceQuestion.GivesTheSameQuantity, preset)
        assertEquals(same, proposed(false, false, true))
        assertFalse(same.invitesToCount)
        val nothing = AdviceStep.Propose(FeedingMode.Satiety, null, preset)
        assertEquals(nothing, proposed(false, false, false))
        assertTrue(nothing.invitesToCount)
    }

    private fun day(
        vararg quantities: FeedQuantity,
        of: Int = quantities.size,
        on: Int = -1,
    ) = quantities.mapIndexed { index, quantity ->
        FedMeal(day(on), LocalTime(7 + index, 0), MealSlot(index + 1, of), quantity, FeedingMode.Satiety)
    }

    private fun bases(plan: MealPlan) = plan.meals.map { it.basis }.toSet()

    @Test
    fun `G12_27 - de deux à quatre repas, le total d'hier partagé, même sans effectif`() {
        val twice = day(FeedQuantity.Grams(4_000), FeedQuantity.Grams(4_000))
        val plan = planner.plan(request(audrey, twice))
        assertEquals(List(4) { 2_000L }, plan.grams())
        assertEquals(setOf<MealBasis>(MealBasis.SharedDay(day(-1))), bases(plan))
        assertEquals(List(4) { 2_000L }, planner.plan(request(audrey, twice).copy(fishCount = null)).grams())
    }

    @Test
    fun `G12_28 - de quatre à deux repas, 8 100 g deviennent deux fois 4 050 g`() {
        val plan = planner.plan(request(audrey.copy(times = hours(7, 19)), satietyDay(day(-1))))
        assertEquals(listOf(4_050L, 4_050L), plan.grams())
        assertEquals(setOf<MealBasis>(MealBasis.SharedDay(day(-1))), bases(plan))
    }

    @Test
    fun `G12_29 - le reste va aux premiers repas, la somme est exacte`() {
        val grams = planner.plan(request(audrey, day(FeedQuantity.Grams(2_093), FeedQuantity.Grams(2_093)))).grams()
        assertEquals(listOf(1_047L, 1_047L, 1_046L, 1_046L), grams)
        val halves = planner.plan(request(audrey, day(FeedQuantity.Units(2, "bol"), FeedQuantity.Units(3, "bol")))).meals
        assertEquals(listOf(2L, 1L, 1L, 1L).map { Reading.Known(FeedQuantity.Units(it, "bol")) }, halves.map { it.quantity })
    }

    @Test
    fun `G12_30 - sans jour complet, la référence, ou un champ vide sans effectif`() {
        val partial = request(audrey, day(FeedQuantity.Grams(4_000), of = 2))
        assertEquals(List(4) { 1_046L }, planner.plan(partial).grams())
        assertEquals(setOf<MealBasis>(MealBasis.ReferenceToAdjust), bases(planner.plan(partial)))
        val unknown = planner.plan(partial.copy(fishCount = null)).meals.map { it.quantity }
        assertEquals(List(4) { Reading.unknown(Missing.FishCount) }, unknown)
    }

    private companion object {
        val packs = "core/packs/src/commonMain/composeResources/files/packs"
        val loader = PackLoader { path -> (File("../../$packs/$path").takeIf { it.exists() } ?: File("$packs/$path")).readBytes() }
        val proposed = OverReferenceReader.read(runBlocking { loader.load(EmbeddedPacks.RULES_ADVISOR) })
    }
}
