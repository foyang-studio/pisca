package tech.foyang.pisca.core.domain.tank

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FeedingChoicesTest {
    private val seven = LocalTime(7, 0)
    private val meals = RealSpeciesPack.parameters.meals

    @Test
    fun `chaque méthode dit si ses réglages suffisent`() {
        fun fitting(choices: FeedingChoices) = FeedingMode.entries.filter { choices.fits(it) }
        val always = listOf(FeedingMode.Satiety, FeedingMode.Calculated)
        val grams = FeedQuantity.Grams(500)
        assertEquals(always, fitting(FeedingChoices()))
        assertEquals(always + FeedingMode.OwnPercent, fitting(FeedingChoices(ownPct = 3.0)))
        assertEquals(always + FeedingMode.OwnQuantities, fitting(FeedingChoices(listOf(seven), ownQuantities = mapOf(seven to grams))))
        assertEquals(always, fitting(FeedingChoices(listOf(seven), ownQuantities = mapOf(LocalTime(8, 0) to grams))))
    }

    @Test
    fun `les heures de l'éleveur passent avant celles du pack, que seul « À satiété » prend`() {
        assertEquals(listOf(seven), FeedingChoices(listOf(seven)).feeding(FeedingMode.Satiety, meals).times)
        assertEquals(meals.defaultPreset.times, FeedingChoices().feeding(FeedingMode.Satiety, meals).times)
        assertEquals(emptyList(), FeedingChoices().feeding(FeedingMode.Calculated, meals).times)
    }

    @Test
    fun `un réglage impossible est refusé dès la saisie`() {
        assertFailsWith<IllegalArgumentException> { FeedingChoices(listOf(seven, seven)) }
        assertFailsWith<IllegalArgumentException> { FeedingChoices(ownPct = 0.0) }
        assertFailsWith<IllegalArgumentException> { FeedingChoices(ownPct = 100.1) }
        assertFailsWith<IllegalArgumentException> { OverReferenceSettings(consecutiveDays = 0) }
        assertFailsWith<IllegalArgumentException> { OverReferenceSettings(overReferencePct = ExactDecimal(-1, 0)) }
    }

    @Test
    fun `la méthode lue est celle du bac`() =
        runTest {
            val settings =
                object : TankFeedingSettings {
                    override suspend fun choices(
                        farmId: FarmId,
                        tankId: TankId,
                    ) = FeedingChoices(ownPct = 3.0)

                    override suspend fun save(
                        farmId: FarmId,
                        tankId: TankId,
                        mode: FeedingMode,
                        choices: FeedingChoices,
                    ) = error("lecture seule")
                }
            val tank = Tank(TankId.new(), FarmId.new(), "Bac 1", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.OwnPercent)
            assertEquals(FeedingChoices(ownPct = 3.0).feeding(FeedingMode.OwnPercent, meals), ReadTankFeeding(settings, meals)(tank))
        }
}
