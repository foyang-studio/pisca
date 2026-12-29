package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.meal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.hours

/** La boîte de l'accueil (US-03) est une unité de mesure (CA-29.3), et son poids ne se lit que d'une façon. */
class MeasuringBoxTest {
    private val base = TestBase()

    private fun answers(grams: Int?) =
        FarmDraft(
            name = "Ferme A",
            countryCode = "CM",
            timeZone = "Africa/Douala",
            speciesId = "clarias-gariepinus",
            cycleStarted = false,
            measuringBoxGrams = grams,
            tanks = listOf(TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000))),
        )

    private suspend fun open(grams: Int?): HusbandryFixture {
        val farm = base.setup.complete(answers(grams))
        return HusbandryFixture(base, farm, base.tanks.tanks(farm.id).single())
    }

    private suspend fun HusbandryFixture.correct(grams: Int?) {
        val tank = answers(grams).tanks.single().copy(id = tank.id)
        base.correction.correct(farm.id, answers(grams).copy(tanks = listOf(tank)))
    }

    private suspend fun HusbandryFixture.box(): FeedingUnit = base.units.units(farm.id).single { it.measuringBox }

    private suspend fun HusbandryFixture.farmGrams() = base.farms.farm(farm.id)!!.measuringBoxGrams

    private suspend fun HusbandryFixture.weights() = base.units.weights(farm.id).map { it.fullG }

    private fun weight(
        unit: FeedingUnit,
        grams: Long,
        feedId: String? = null,
    ) = UnitWeight(unit.id.value, grams, LocalDateTime(TODAY, LocalTime(6, 0)), feedId)

    @Test
    fun `un repas donné à la boîte de l'accueil a ses grammes`() =
        runTest {
            with(open(180)) {
                val batch = start()
                batch.record(meal(FeedQuantity.Units(3, box().id.value)))
                assertEquals(270, batch.totals().fedG)
            }
        }

    @Test
    fun `corriger la boîte vaut pour la suite, sans toucher aux repas déjà donnés`() =
        runTest {
            with(open(180)) {
                val batch = start()
                batch.record(meal(FeedQuantity.Units(2, box().id.value)))
                base.clock.set(base.clock.now() + 2.hours)
                correct(200)
                assertEquals(180, batch.totals().fedG)
                batch.record(meal(FeedQuantity.Units(2, box().id.value), rank = 3))
                assertEquals(380, batch.totals().fedG)
                assertEquals(1, base.count("feeding_unit"))
            }
        }

    @Test
    fun `une horloge qui recule n'empêche pas la dernière correction de valoir`() =
        runTest {
            with(open(180)) {
                base.clock.set(base.clock.now() - 2.hours)
                correct(200)
                val box = box().id
                base.units.weigh(farm.id, weight(box(), 90, feedId = "autre"))
                assertEquals(200, farmGrams())
                val latest =
                    base.units
                        .weights(
                            farm.id,
                        ).filter { it.unitId == box.value && it.feedId == null }
                        .sortedBy { it.effectiveFrom }
                        .last()
                assertEquals(200, latest.fullG)
            }
        }

    @Test
    fun `un poids saisi ou annulé parmi les unités se lit aussi sur la ferme`() =
        runTest {
            with(open(180)) {
                val id = base.units.weigh(farm.id, weight(box(), 210))
                assertEquals(210, farmGrams())
                base.units.weigh(farm.id, weight(box(), 90, feedId = "flottant"))
                base.units.weigh(farm.id, weight(base.units.add(farm.id, "seau"), 5_000))
                assertEquals(210, farmGrams())
                base.units.reverseWeight(farm.id, id)
                assertEquals(180, farmGrams())
            }
        }

    @Test
    fun `sans boîte pas d'unité, et une boîte retirée puis remise reste la même`() =
        runTest {
            with(open(null)) {
                assertEquals(emptyList(), base.units.units(farm.id))
                correct(180)
                val box = box()
                val id = base.units.weigh(farm.id, weight(box, 200))
                correct(null)
                assertEquals(null, farmGrams())
                assertEquals(box.copy(inUse = false), box())
                base.units.weigh(farm.id, weight(box, 90, feedId = "flottant"))
                base.units.reverseWeight(farm.id, id)
                assertEquals(null, farmGrams())
                correct(180)
                assertEquals(box, box())
                assertEquals(listOf(180L, 90L), weights())
            }
        }

    @Test
    fun `une boîte pas encore pesée s'emploie tout de suite, et ses grammes arrivent avec son poids`() =
        runTest {
            with(open(null)) {
                val box = base.units.useMeasuringBox(farm.id)
                assertEquals(FeedingUnit(box.id, name = null, measuringBox = true, inUse = true), box())
                assertEquals(null, farmGrams())
                assertEquals(emptyList(), weights())
                val batch = start()
                batch.record(meal(FeedQuantity.Units(2, box.id.value)))
                assertEquals(1, batch.totals().mealsWithoutGrams)

                // Les paramètres enregistrés sans toucher au poids laissent la boîte en place.
                correct(null)
                assertEquals(box, box())

                base.units.weigh(farm.id, weight(box, 180).copy(appliesToPast = true))
                assertEquals(180, farmGrams())
                assertEquals(0 to 180L, batch.totals().let { it.mealsWithoutGrams.toInt() to it.fedG })
            }
        }

    @Test
    fun `une boîte qui ne sert plus n'a plus de poids sur la ferme, et le retrouve quand elle ressert`() =
        runTest {
            with(open(180)) {
                val box = box()
                base.units.setInUse(farm.id, box.id, false)
                assertEquals(null, farmGrams())
                assertEquals(listOf(180L), weights())
                assertEquals(box, base.units.useMeasuringBox(farm.id))
                assertEquals(180, farmGrams())
                val lines = base.count("outbox")
                base.units.useMeasuringBox(farm.id)
                assertEquals(lines, base.count("outbox"))
                assertRefused(HusbandryRefusal.UnknownUnit) { base.units.setInUse(farm.id, PiscaId.new(), false) }
            }
        }

    @Test
    fun `la boîte prend le nom que l'éleveur lui donne`() =
        runTest {
            with(open(180)) {
                assertEquals(null, box().name)
                base.units.rename(farm.id, box().id, " gobelet ")
                val lines = base.count("outbox")
                base.units.rename(farm.id, box().id, "gobelet")
                assertEquals(lines, base.count("outbox"))
                assertEquals("gobelet", box().name)
                assertRefused(HusbandryRefusal.UnknownUnit) { base.units.rename(farm.id, PiscaId.new(), "bol") }
                assertFailsWith<IllegalArgumentException> { base.units.rename(farm.id, box().id, " ") }
            }
        }
}
