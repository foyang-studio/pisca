package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.NoteAppetite
import tech.foyang.pisca.core.domain.husbandry.UndoFed
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.domain.today.ReadFarmDay
import tech.foyang.pisca.core.domain.today.ReadTankDay
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** La journée de toute la ferme, relue d'une vraie base avec le vrai pack, et les gestes qui la changent. */
class FarmDayChainTest {
    private val base = TestBase()
    private val read =
        ReadFarmDay(
            base.farms,
            base.tanks,
            base.batches,
            base.units,
            ReadTankDay(base.journal, base.feeding, EmbeddedFarmPacks()),
            base.clock,
        )

    private suspend fun day(farmId: FarmId): FarmDay = assertNotNull(read(farmId))

    private fun FarmDay.stocked() = tanks.filterIsInstance<TankDay.Stocked>().single()

    /** Deux bacs, le premier avec un lot de 300. */
    private suspend fun farm(): FarmId {
        val tanks = listOf("Bac 1", "Bac 2").map { TankDraft(it, TankType.Tarp, TankShape.Known(4_000)) }
        val farm = base.setup.complete(FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", true, null, tanks))
        HusbandryFixture(base, farm, base.tanks.tanks(farm.id).first()).start()
        return farm.id
    }

    @Test
    fun `chaque bac a sa journée, à l'heure de la ferme, et un bac sans lot le dit`() =
        runTest {
            val day = day(farm())
            assertEquals(LocalDateTime(TODAY, LocalTime(6, 0)), day.readAt)
            assertEquals(listOf("Bac 1", "Bac 2"), day.tanks.map { it.tank.name })
            assertEquals(
                listOf(7, 11, 15, 19),
                day
                    .stocked()
                    .plan.meals
                    .map { it.planned.time.hour },
            )
            assertIs<TankDay.Empty>(day.tanks.last())
            assertNull(read(FarmId.new()))
        }

    @Test
    fun `un lot clôturé libère son bac, un lot sans espèce connue le dit`() =
        runTest {
            val farmId = farm()
            val batch = day(farmId).stocked().plan.batch
            base.batches.close(farmId, batch.id)
            assertIs<TankDay.Empty>(day(farmId).tanks.first())

            val other = HusbandryFixture.create(base)
            val started = other.start()
            assertEquals(started.id, assertIs<TankDay.UnknownSpecies>(day(other.farm.id).tanks.single()).batch.id)
        }

    @Test
    fun `un repas est à venir, à donner, puis pas encore noté quand le suivant est arrivé`() =
        runTest {
            val stocked = day(farm()).stocked()

            fun at(
                hour: Int,
                minute: Int = 0,
            ) = stocked.plan.meals.map { stocked.moment(it, LocalTime(hour, minute)) }
            val (unrecorded, due, upcoming) = Triple(MealMoment.Unrecorded, MealMoment.Due, MealMoment.Upcoming)
            assertEquals(listOf(upcoming, upcoming, upcoming, upcoming), at(6, 59))
            assertEquals(listOf(due, upcoming, upcoming, upcoming), at(7))
            assertEquals(listOf(due, upcoming, upcoming, upcoming), at(10, 59))
            assertEquals(listOf(unrecorded, due, upcoming, upcoming), at(11))
            // Le dernier, à 19 h après celui de 15 h, attend quatre heures lui aussi.
            assertEquals(listOf(unrecorded, unrecorded, unrecorded, due), at(22, 59))
            assertEquals(listOf(unrecorded, unrecorded, unrecorded, unrecorded), at(23))
        }

    @Test
    fun `le dernier repas ne passe jamais minuit, et un repas seul tient toute la journée`() =
        runTest {
            val stocked = day(farm()).stocked()

            fun last(vararg hours: Int): MealMoment {
                val meals =
                    hours.mapIndexed { index, hour ->
                        val meal = stocked.plan.meals.first()
                        meal.copy(slot = MealSlot(index + 1, hours.size), planned = meal.planned.copy(time = LocalTime(hour, 0)))
                    }
                return stocked.copy(plan = stocked.plan.copy(meals = meals)).moment(meals.last(), LocalTime(23, 59, 59))
            }
            assertEquals(MealMoment.Due, last(8))
            assertEquals(MealMoment.Due, last(8, 16))
            assertEquals(MealMoment.Unrecorded, last(8, 15))
        }

    @Test
    fun `« Nourri », l'appétit et « Annuler » se relisent, et le journal garde tout`() =
        runTest {
            val farmId = farm()
            val feed = MarkFed(base.journal)
            val note = NoteAppetite(base.journal)
            val undo = UndoFed(base.journal)

            suspend fun first() = day(farmId).stocked().let { it to it.plan.meals.first() }

            val (before, meal) = first()
            assertRefused(HusbandryRefusal.UnknownEvent) { note(before.plan, meal, Appetite.AteFast) }
            val fed = feed(before.plan, meal)

            val (after, given) = first()
            assertEquals(MealMoment.Fed, after.moment(given, LocalTime(6, 0)))
            note(after.plan, given, Appetite.AteFast)
            note(after.plan, given, Appetite.Leftover)
            val (noted, corrected) = first()
            assertEquals(Appetite.Leftover, corrected.appetite)
            val written = base.count("appetite_event")
            note(noted.plan, corrected, Appetite.Leftover)
            assertEquals(written, base.count("appetite_event"))

            undo(noted.plan.batch, fed)
            val (undone, again) = first()
            assertEquals(null to null, again.fed to again.appetite)
            assertEquals(MealMoment.Upcoming, undone.moment(again, LocalTime(6, 0)))
            assertRefused(HusbandryRefusal.UnknownEvent) { undo(undone.plan.batch, fed) }
        }

    @Test
    fun `une unité sans poids n'invente pas de grammes, puis son poids les donne`() =
        runTest {
            val farmId = farm()
            val bowl = base.units.add(farmId, "bol")
            val quantity = FeedQuantity.Units(3, bowl.id.value)
            val before = day(farmId)
            val meal =
                before
                    .stocked()
                    .plan.meals
                    .first()
            assertEquals(Reading.unknown(Missing.UnitWeight), before.grams(meal, quantity))
            assertEquals(Reading.Known(500L), before.grams(meal, FeedQuantity.Grams(500)))

            base.units.weigh(farmId, UnitWeight(bowl.id.value, 180, LocalDateTime(LocalDate(2027, 1, 1), LocalTime(0, 0))))
            assertEquals(Reading.Known(270L), day(farmId).grams(meal, quantity))
        }

    @Test
    fun `« à satiété », le bouton propose dans l'unité pesée, et se corrige d'une demie`() =
        runTest {
            val farmId = farm()
            val grams = day(farmId).let { it.offer(it.stocked(), it.firstMeal()) }
            assertIs<FeedQuantity.Grams>(grams)

            val bowl = base.units.add(farmId, "bol")
            base.units.weigh(farmId, UnitWeight(bowl.id.value, 180, LocalDateTime(LocalDate(2027, 1, 1), LocalTime(0, 0))))
            val day = day(farmId)
            val tank = day.stocked()
            val offered = assertIs<FeedQuantity.Units>(day.offer(tank, day.firstMeal()))
            assertEquals(offered, day.inMeasure(day.firstMeal(), grams.grams))

            fun halves(count: Long) = FeedQuantity.Units(count, bowl.id.value)
            // 90 g la demie : 134 g en font une, 135 g deux ; un repas n'est jamais arrondi à rien.
            assertEquals(listOf(1L, 1L, 2L, 11L).map(::halves), listOf(1L, 134L, 135L, 990L).map { day.inMeasure(day.firstMeal(), it) })
            assertEquals(listOf(halves(12), halves(10)), listOf(true, false).map { day.stepped(tank, halves(11), it) })
            assertEquals(listOf(halves(0), halves(1)), listOf(halves(0), null).map { day.stepped(tank, it, up = it == null) })
            assertEquals(
                listOf(600L, 400L, 0L),
                listOf(500L to true, 500L to false, 40L to false)
                    .map { (from, up) -> day.stepped(tank, FeedQuantity.Grams(from), up) }
                    .map { assertIs<FeedQuantity.Grams>(it).grams },
            )
        }

    @Test
    fun `un bac sans méthode choisie suit une proposition, et cesse dès que l'éleveur choisit`() =
        runTest {
            val farmId = farm()
            val tank = day(farmId).stocked().tank
            assertTrue(day(farmId).stocked().proposed)
            base.feeding.save(farmId, tank.id, tank.feedingMode, FeedingChoices(times = listOf(LocalTime(8, 0), LocalTime(17, 0))))
            assertFalse(day(farmId).stocked().proposed)
        }

    @Test
    fun `un repas noté après coup garde l'heure dite, pas celle du geste`() =
        runTest {
            val farmId = farm()
            val at = base.clock.now() - 2.hours
            val day = day(farmId)
            MarkFed(base.journal)(day.stocked().plan, day.firstMeal(), at = at)
            assertEquals(at, day(farmId).firstMeal().fed?.at)
        }

    @Test
    fun `une heure à venir est refusée, et rien n'est écrit`() =
        runTest {
            val farmId = farm()
            val day = day(farmId)
            assertRefused(HusbandryRefusal.InTheFuture) {
                MarkFed(base.journal)(day.stocked().plan, day.firstMeal(), at = base.clock.now() + 1.minutes)
            }
            assertNull(day(farmId).firstMeal().fed)
        }

    @Test
    fun `une habitude prise dans une unité retirée du service ne la propose plus`() =
        runTest {
            val farmId = farm()
            val (bowl, bucket) = listOf("bol", "seau").map { base.units.add(farmId, it) }
            base.units.weigh(farmId, UnitWeight(bowl.id.value, 180, LocalDateTime(LocalDate(2027, 1, 1), LocalTime(0, 0))))
            val given = listOf(FeedQuantity.Units(3, bowl.id.value), FeedQuantity.Units(4, bucket.id.value))
            val plan = day(farmId).stocked().plan
            given.forEachIndexed { index, quantity -> MarkFed(base.journal)(plan, plan.meals[index], quantity) }
            base.clock.set(base.clock.now() + 1.days)

            suspend fun offers(): List<FeedQuantity?> {
                val day = day(farmId)
                return day
                    .stocked()
                    .plan.meals
                    .take(2)
                    .map { day.offer(day.stocked(), it) }
            }
            assertEquals(given, offers())
            base.units.setInUse(farmId, bowl.id, false)
            base.units.setInUse(farmId, bucket.id, false)
            // Le bol avait un poids, le seau non : ses grammes ne s'inventent pas.
            assertEquals(listOf(FeedQuantity.Grams(270), null), offers())
        }

    private fun FarmDay.firstMeal() = stocked().plan.meals.first()
}
