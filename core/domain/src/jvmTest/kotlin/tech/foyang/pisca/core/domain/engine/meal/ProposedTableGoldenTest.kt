package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.audrey
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.day
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.grams
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.planner
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.request
import tech.foyang.pisca.core.domain.engine.meal.MealFixtures.today
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.PackLoader
import tech.foyang.pisca.core.packs.rules.OverReferenceReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** G12.31 à G12.34 : l'éleveur n'a pas choisi de table (écart G6.1, décision de la Coordination du 2026-12-28). */
class ProposedTableGoldenTest {
    private val calculated = TankFeeding(FeedingMode.Calculated)
    private val packs = "core/packs/src/commonMain/composeResources/files/packs"
    private val loader = PackLoader { path -> (File("../../$packs/$path").takeIf { it.exists() } ?: File("$packs/$path")).readBytes() }
    private val satiety = TankFeeding(FeedingMode.Satiety, audrey.times)
    private val proposed = OverReferenceReader.read(runBlocking { loader.load(EmbeddedPacks.RULES_ADVISOR) })

    @Test
    fun `G12_31 - ration calculée sans table choisie, la table de terrain, deux repas de 1 369 g`() {
        assertEquals(RationTable.Field, calculated.table)
        assertEquals(listOf(1_369L, 1_369L), planner.plan(request(calculated)).grams())
    }

    @Test
    fun `G12_32 - à satiété sans historique, 684 g proposés, et la référence de la carte ne bouge pas`() {
        val plan = planner.plan(request(satiety))
        assertEquals(List(4) { 684L }, plan.grams())
        assertEquals(setOf<MealBasis>(MealBasis.ReferenceToAdjust), plan.meals.map { it.basis }.toSet())
        assertEquals(List(4) { Reading.Known(1_046L) }, plan.meals.map { it.referenceG })
        assertEquals(Reading.Known(4_185L), plan.referenceG)
    }

    @Test
    fun `G12_33 - la carte garde son seuil de 5 231 g, quelle que soit la table du bac`() {
        for (table in RationTable.entries) {
            val feeding = satiety.copy(table = table)
            assertEquals(false, triggered(5_231) { request(feeding, date = it) }, "$table")
            assertEquals(true, triggered(5_232) { request(feeding, date = it) }, "$table")
        }
    }

    @Test
    fun `G12_34 - alevins de 1 g, la référence suit la proposition, plus haute que la table mélangée`() {
        val plan = planner.plan(fry(1.0, 28.0))
        assertEquals(List(4) { 338L }, plan.grams())
        assertEquals(Reading.Known(1_350L), plan.referenceG)
        assertEquals(List(4) { Reading.Known(338L) }, plan.meals.map { it.referenceG })
        assertEquals(false, triggered(1_687) { fry(1.0, 28.0, date = it) })
        assertEquals(true, triggered(1_688) { fry(1.0, 28.0, date = it) })
    }

    @Test
    fun `suivre la proposition de l'app ne déclenche jamais la carte, à tout poids et toute température`() {
        for (table in RationTable.entries) {
            for (weightG in listOf(1.0, 1.5, 2.0, 2.5, 3.0, 6.0, 15.0, 40.0, 150.0, 600.0, 1_000.0)) {
                for (waterC in 16..32) {
                    val given = planner.plan(fry(weightG, waterC.toDouble(), table)).grams().sum()
                    val card = triggered(given) { fry(weightG, waterC.toDouble(), table, it) }
                    assertEquals(false, card, "$table, $weightG g, $waterC °C, $given g")
                }
            }
        }
    }

    private fun fry(
        weightG: Double,
        waterC: Double,
        table: RationTable = satiety.table,
        date: LocalDate = today,
    ) = MealPlanRequest(date, 10_000, weightG, satiety.copy(table = table), measuredWaterTempC = waterC)

    /** La carte, après trois jours à [givenG] grammes. */
    private fun triggered(
        givenG: Long,
        request: (LocalDate) -> MealPlanRequest,
    ): Boolean {
        val days =
            (-3..-1).map { offset ->
                DailyFeed(day(offset), FeedingMode.Satiety, Reading.Known(givenG), planner.plan(request(day(offset))).referenceG)
            }
        val reading = OverReferenceRule(proposed).evaluate(today, days, Money(1_300, CurrencyCode.XAF))
        return (reading as OverReferenceReading.Known).value.triggered
    }
}
