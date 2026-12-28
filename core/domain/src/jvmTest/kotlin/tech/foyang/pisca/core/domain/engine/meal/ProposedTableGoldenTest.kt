package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.coroutines.runBlocking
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

/** G12.31 à G12.33 : l'éleveur n'a pas choisi de table (écart G6.1, décision de la Coordination du 2026-12-28). */
class ProposedTableGoldenTest {
    private val calculated = TankFeeding(FeedingMode.Calculated)
    private val packs = "core/packs/src/commonMain/composeResources/files/packs"
    private val loader = PackLoader { path -> (File("../../$packs/$path").takeIf { it.exists() } ?: File("$packs/$path")).readBytes() }
    private val satiety = TankFeeding(FeedingMode.Satiety, audrey.times)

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
        val proposed = OverReferenceReader.read(runBlocking { loader.load(EmbeddedPacks.RULES_ADVISOR) })

        fun triggered(
            feeding: TankFeeding,
            givenG: Long,
        ): Boolean {
            val days =
                (-3..-1).map {
                    DailyFeed(day(it), feeding.mode, Reading.Known(givenG), planner.plan(request(feeding, date = day(it))).referenceG)
                }
            val reading = OverReferenceRule(proposed).evaluate(today, days, Money(1_300, CurrencyCode.XAF))
            return (reading as OverReferenceReading.Known).value.triggered
        }
        for (table in RationTable.entries) {
            assertEquals(false, triggered(satiety.copy(table = table), 5_231), "$table")
            assertEquals(true, triggered(satiety.copy(table = table), 5_232), "$table")
        }
    }
}
