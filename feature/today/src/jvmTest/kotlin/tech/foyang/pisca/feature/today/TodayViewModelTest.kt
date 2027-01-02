package tech.foyang.pisca.feature.today

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/** Les gestes de la journée : un seul enregistre, rien ne s'écrit deux fois, et tout se défait. */
@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {
    private val main = StandardTestDispatcher()
    private val real = RealFarm().fedYesterday()
    private val failures = mutableListOf<Throwable>()

    @BeforeTest
    fun before() = Dispatchers.setMain(main)

    @AfterTest
    fun after() = Dispatchers.resetMain()

    private fun TestScope.model(farm: RealFarm = real): TodayViewModel =
        TodayViewModel(farm.active, farm.farms, farm.tankStore, farm.read, farm.gestures, failures::add).also { runCurrent() }

    private fun RealFarm.todayMeals() =
        events.filter { it.date == RealFarm.DAY && it.entry is HusbandryEntry.Meal && !it.reversed }.map {
            (it.entry as HusbandryEntry.Meal).meal.quantity to it.at.toLocalDateTime(RealFarm.DOUALA).time
        }

    private fun boxes(halves: Long) = FeedQuantity.Units(halves, real.box.id.value)

    private fun TodayViewModel.meal(rank: Int) = checkNotNull(state.value.day?.line(real.key(rank))).meal

    @Test
    fun `un geste enregistre la quantite proposee, et un double appui n'ecrit qu'une fois`() =
        runTest(main) {
            real.at(7, 10).gate = CompletableDeferred()
            val model = model()
            repeat(2) { model.feed(real.key(1)) }
            runCurrent()
            assertEquals(setOf(real.key(1)), model.state.value.entry.saving)
            real.gate?.complete(Unit)
            runCurrent()
            model.feed(real.key(1))
            runCurrent()
            assertEquals(listOf<Pair<FeedQuantity, LocalTime>>(boxes(11) to LocalTime(7, 10)), real.todayMeals())
            assertEquals(boxes(11), assertIs<DayNotice.Fed>(model.state.value.entry.notice).quantity)
        }

    @Test
    fun `« un peu plus » corrige sans rien enregistrer, puis Nourri enregistre la correction`() =
        runTest(main) {
            real.at(7)
            val model = model()
            repeat(3) { model.adjust(real.key(1), up = true) }
            model.adjust(real.key(1), up = false)
            runCurrent()
            assertTrue(real.todayMeals().isEmpty())
            model.feed(real.key(1))
            runCurrent()
            assertEquals(listOf<FeedQuantity>(boxes(13)), real.todayMeals().map { it.first })
            assertTrue(
                model.state.value.entry.adjusted
                    .isEmpty(),
            )
        }

    @Test
    fun `l'annonce dure dix secondes, et defaire reste possible apres`() =
        runTest(main) {
            real.at(7)
            val model = model()
            model.feed(real.key(1))
            runCurrent()
            advanceTimeBy(10.seconds)
            assertIs<DayNotice.Fed>(model.state.value.entry.notice)
            runCurrent()
            assertNull(model.state.value.entry.notice)
            model.undo(real.key(1))
            runCurrent()
            assertNull(model.meal(1).fed)
            assertTrue(real.todayMeals().isEmpty())
            model.feed(real.key(1))
            runCurrent()
            model.undo(real.key(1))
            runCurrent()
            assertNull(model.state.value.entry.notice)
            assertEquals(2, real.events.count { it.reversed })
        }

    @Test
    fun `un repas note apres coup porte l'heure prevue, ou celle que dit l'eleveur`() =
        runTest(main) {
            real.at(15, 20)
            val model = model()
            model.feed(real.key(1))
            model.feed(real.key(2), at = LocalTime(11, 45))
            model.feed(real.key(3))
            runCurrent()
            assertEquals(listOf(LocalTime(7, 0), LocalTime(11, 45), LocalTime(15, 20)), real.todayMeals().map { it.second })
        }

    @Test
    fun `sans quantite connue, Nourri demande au lieu d'inventer`() =
        runTest(main) {
            val unknown = RealFarm(stockedCount = null).at(7)
            val model = model(unknown)
            model.feed(unknown.key(1))
            runCurrent()
            assertEquals(unknown.key(1), model.state.value.entry.opened)
            assertTrue(unknown.events.isEmpty())
            model.feed(unknown.key(1), FeedQuantity.Grams(900))
            runCurrent()
            assertEquals(listOf<FeedQuantity>(FeedQuantity.Grams(900)), unknown.todayMeals().map { it.first })
            assertNull(model.state.value.entry.opened)
        }

    @Test
    fun `une panne garde la correction et se dit, un refus attendu se relit seulement`() =
        runTest(main) {
            real.at(7).writeFailure = IllegalStateException("disque plein")
            val model = model()
            model.adjust(real.key(1), up = true)
            model.feed(real.key(1))
            runCurrent()
            val entry = model.state.value.entry
            assertEquals(DayNotice.Failed, entry.notice)
            assertEquals(mapOf<MealKey, FeedQuantity>(real.key(1) to boxes(12)), entry.adjusted)
            assertTrue(entry.saving.isEmpty())
            assertEquals(1, failures.size)

            real.writeFailure = HusbandryRefusedException(HusbandryRefusal.MealAlreadyFed)
            model.feed(real.key(1))
            runCurrent()
            assertNull(model.state.value.entry.notice)
            assertEquals(1, failures.size)
        }

    @Test
    fun `une lecture ratee se dit, et reessayer la reprend`() =
        runTest(main) {
            real.at(7).readFailure = IllegalStateException("base illisible")
            val model = model()
            assertTrue(model.state.value.loaded && model.state.value.unreadable)
            real.readFailure = null
            model.refresh()
            runCurrent()
            assertEquals(false, model.state.value.unreadable)
            assertEquals(setOf(real.tanks.first().id), model.state.value.stocked)
        }

    @Test
    fun `l'appetit se note en un geste et se corrige`() =
        runTest(main) {
            real.at(7)
            val model = model()
            model.feed(real.key(1))
            runCurrent()
            model.note(real.key(1), Appetite.AteFast)
            runCurrent()
            model.note(real.key(1), Appetite.Refused)
            runCurrent()
            assertEquals(Appetite.Refused, model.meal(1).appetite)
        }

    /** Chaque étage le refuse seul : l'écran demande la quantité, et le geste n'écrit rien. */
    @Test
    fun `une quantite nulle n'est pas un repas donne`() =
        runTest(main) {
            real.at(7)
            val model = model()
            model.feed(real.key(1), FeedQuantity.Grams(0))
            runCurrent()
            assertEquals(real.key(1), model.state.value.entry.opened)
            val line = checkNotNull(real.day().line(real.key(1)))
            val refused =
                assertFailsWith<HusbandryRefusedException> { real.gestures.feed(line.tank.plan, line.meal, FeedQuantity.Grams(0)) }
            assertEquals(HusbandryRefusal.NoQuantity, refused.refusal)
            assertTrue(real.todayMeals().isEmpty())
        }

    @Test
    fun `une heure a venir est refusee et se dit, et la quantite tapee reste`() =
        runTest(main) {
            real.at(7, 5)
            val model = model()
            model.feed(real.key(1), boxes(8), LocalTime(7, 6))
            runCurrent()
            val entry = model.state.value.entry
            assertEquals(DayNotice.InFuture, entry.notice)
            assertEquals(mapOf<MealKey, FeedQuantity>(real.key(1) to boxes(8)), entry.adjusted)
            assertTrue(entry.saving.isEmpty() && real.todayMeals().isEmpty() && failures.isEmpty())
        }
}
