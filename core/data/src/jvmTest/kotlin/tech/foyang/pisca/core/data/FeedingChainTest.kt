package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingOpening
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.domain.feeding.MealEntry
import tech.foyang.pisca.core.domain.feeding.OpenFeeding
import tech.foyang.pisca.core.domain.feeding.SaveFeeding
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.today.ReadTankDay
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

/** La méthode d'un bac (US-29), de ce que l'écran propose à ce que le plan du jour relit, sur une vraie base et le vrai pack. */
class FeedingChainTest {
    private val base = TestBase()
    private val save = SaveFeeding(base.feeding)
    private val usual = listOf(7, 11, 15, 19).map { LocalTime(it, 0) }

    private class Active(
        private val id: FarmId,
    ) : ActiveFarm {
        override val state: StateFlow<ActiveFarmState> = MutableStateFlow(ActiveFarmState.Loading)

        override suspend fun current(): FarmId = id

        override suspend fun select(farmId: FarmId) = Unit
    }

    private suspend fun tank(): Tank {
        val draft = TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000))
        val farm = base.setup.complete(FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", true, null, listOf(draft)))
        return base.tanks.tanks(farm.id).single()
    }

    private suspend fun open(tank: Tank): FeedingOpening {
        val packs = EmbeddedFarmPacks()
        val current = ReadCurrentBatches(base.batches, base.journal, packs, base.clock)
        val tanks = ReadTanks(Active(tank.farmId), base.farms, base.tanks, current)
        return OpenFeeding(tanks, base.farms, base.feeding, base.units, packs)(tank.id)
    }

    private suspend fun desk(tank: Tank): FeedingDesk = assertIs<FeedingOpening.Ready>(open(tank)).desk

    private fun FeedingEntry.times() = meals.map { it.time }

    @Test
    fun `un bac neuf montre la proposition, et la garder telle quelle est un choix`() =
        runTest {
            val tank = tank()
            val desk = desk(tank)
            assertTrue(desk.proposed)
            assertEquals(FeedingMode.Satiety to usual, desk.start.mode to desk.start.times())
            save(desk, desk.start)
            assertFalse(desk(tank).proposed)
            assertEquals(usual, base.feeding.choices(tank.farmId, tank.id).times)
            assertIs<FeedingOpening.Missing>(open(tank.copy(id = TankId.new())))
        }

    @Test
    fun `les heures proposées suivent la méthode, celles de l'éleveur restent`() =
        runTest {
            val tank = tank()
            val desk = desk(tank)
            val calculated = desk.choose(desk.start, FeedingMode.Calculated)
            assertEquals(emptyList(), calculated.times())
            assertEquals(usual, desk.choose(calculated, FeedingMode.OwnQuantities).times())
            val own = calculated.withTime(null, LocalTime(8, 0))
            assertEquals(listOf(LocalTime(8, 0)), desk.choose(own, FeedingMode.Satiety).times())
            save(desk, desk.choose(desk.start, FeedingMode.Satiety))
            // Enregistrées, les mêmes heures sont les siennes.
            val reopened = desk(tank)
            assertEquals(usual, reopened.choose(reopened.start, FeedingMode.Calculated).times())
        }

    @Test
    fun `chaque méthode dit ce qui lui manque, et rien ne s'écrit avant`() =
        runTest {
            val tank = tank()
            val desk = desk(tank)
            val percent = desk.choose(desk.start, FeedingMode.OwnPercent)
            assertEquals(setOf(FeedingProblem.PercentMissing), desk.problems(percent))
            for (wrong in listOf(0L, 10_001L)) {
                assertEquals(setOf(FeedingProblem.PercentOutOfRange), desk.problems(percent.copy(percentHundredths = wrong)))
            }
            assertEquals(emptySet(), desk.problems(percent.copy(percentHundredths = 10_000)))
            val quantities = desk.choose(desk.start, FeedingMode.OwnQuantities)
            assertEquals(setOf(FeedingProblem.QuantityMissing), desk.problems(quantities))
            assertEquals(setOf(FeedingProblem.QuantityMissing), desk.problems(quantities.withAmount(usual.first(), 0).evenly()))
            assertEquals(setOf(FeedingProblem.NoMeal), desk.problems(desk.start.copy(meals = emptyList())))
            assertFailsWith<IllegalArgumentException> { save(desk, quantities) }
            assertEquals(0, base.count("tank_feeding"))
        }

    @Test
    fun `tout se relit, et les réponses d'une autre méthode survivent`() =
        runTest {
            val tank = tank()
            val bowl =
                base.units
                    .add(tank.farmId, "bol")
                    .id.value
            base.feeding.save(
                tank.farmId,
                tank.id,
                FeedingMode.Satiety,
                FeedingChoices(usual, overReference = OverReferenceSettings(enabled = false)),
            )
            val desk = desk(tank)
            val quantities =
                desk
                    .choose(desk.start, FeedingMode.OwnQuantities)
                    .withUnit(bowl)
                    .withAmount(usual.first(), 3)
                    .evenly()
            save(desk, quantities.without(usual.last()).copy(percentHundredths = 250))

            val reopened = desk(tank)
            assertEquals(usual.dropLast(1).map { MealEntry(it, 3) }, reopened.start.meals)
            assertEquals(bowl to 250L, reopened.start.unitId to reopened.start.percentHundredths)
            // Un quatrième repas sans quantité : à satiété, il ne manque rien, et les trois quantités restent enregistrées.
            save(reopened, reopened.choose(reopened.start, FeedingMode.Satiety).withTime(null, usual.last()).copy(percentHundredths = null))
            val stored = base.feeding.choices(tank.farmId, tank.id)
            assertEquals(List(3) { FeedQuantity.Units(3, bowl) }, stored.ownQuantities)
            assertEquals(usual to 2.5, stored.times to stored.ownPct)
            assertFalse(stored.overReference.enabled)
        }

    @Test
    fun `le plan du jour suit la méthode dès qu'elle est enregistrée`() =
        runTest {
            val tank = tank()
            val farm = base.farms.farm(tank.farmId)!!
            HusbandryFixture(base, farm, tank).start()
            val desk = desk(tank)
            val hours = desk.filled(LocalTime(8, 0), 5.hours, LocalTime(18, 0))
            save(
                desk,
                desk
                    .choose(desk.start, FeedingMode.OwnQuantities)
                    .withTimes(hours)
                    .withUnit(null)
                    .withAmount(hours.first(), 400)
                    .evenly(),
            )
            val batch = base.batches.batches(farm.id).single()
            val stored = base.tanks.tanks(farm.id).single()
            val day = assertIs<TankDay.Stocked>(ReadTankDay(base.journal, base.feeding, EmbeddedFarmPacks())(stored, batch, TODAY))
            assertFalse(day.proposed)
            assertEquals(listOf(8, 13, 18), day.plan.meals.map { it.planned.time.hour })
            assertEquals(
                List(3) { FeedQuantity.Grams(400) },
                day.plan.meals.map {
                    it.planned.quantity.let { q ->
                        (q as tech.foyang.pisca.core.domain.engine.Reading.Known).value
                    }
                },
            )
        }

    @Test
    fun `un nombre inconnu se dit pour les méthodes qui calculent, sans les interdire`() =
        runTest {
            val tank = tank()
            assertFalse(desk(tank).lacksCount(FeedingMode.Calculated))
            val fixture = HusbandryFixture(base, base.farms.farm(tank.farmId)!!, tank)
            fixture.start(null)
            val desk = desk(tank)
            assertEquals(listOf(FeedingMode.Calculated, FeedingMode.OwnPercent), FeedingMode.entries.filter(desk::lacksCount).sorted())
            assertEquals(emptySet(), desk.problems(desk.choose(desk.start, FeedingMode.Calculated)))
        }

    @Test
    fun `une heure se déplace avec sa quantité, et changer d'unité les vide`() {
        val (seven, eleven) = usual
        val entry = FeedingEntry(FeedingMode.OwnQuantities, listOf(MealEntry(seven, 3), MealEntry(eleven, 4)), unitId = "bol")
        assertEquals(listOf(MealEntry(eleven, 4), MealEntry(LocalTime(12, 0), 3)), entry.withTime(seven, LocalTime(12, 0)).meals)
        assertEquals(entry, entry.withTime(seven, eleven))
        assertEquals(entry, entry.withUnit("bol"))
        assertTrue(entry.withUnit(null).meals.all { it.amount == null })
        assertNull(
            FeedingEntry(FeedingMode.Satiety, listOf(MealEntry(seven)))
                .evenly()
                .meals
                .single()
                .amount,
        )
    }
}
