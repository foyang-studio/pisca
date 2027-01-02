package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealPlanRequest
import tech.foyang.pisca.core.domain.engine.meal.MealPlanner
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.domain.engine.meal.TankFeeding
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.fedMeals
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadTankFeeding
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Les réglages d'alimentation d'un bac (US-29), de la base jusqu'au plan de repas du jour. */
class TankFeedingTest {
    private val seven = LocalTime(7, 0)
    private val noon = LocalTime(12, 0)

    private val HusbandryFixture.read get() = ReadTankFeeding(base.feeding, RealSpeciesPack.parameters.meals)

    private suspend fun HusbandryFixture.stored() = base.tanks.tanks(farm.id).single()

    private suspend fun HusbandryFixture.outbox() = base.db.outboxDao().forScope("farm:${farm.id.value}")

    @Test
    fun `un bac sans réglage suit les quatre heures du pack, à satiété`() =
        runTest {
            with(HusbandryFixture.create()) {
                val feeding = read(stored())
                assertEquals(FeedingMode.Satiety, feeding.mode)
                assertEquals(listOf(7, 11, 15, 19).map { LocalTime(it, 0) }, feeding.times)
                assertEquals(0, base.count("tank_feeding"))
            }
        }

    @Test
    fun `« Mes quantités » réglées puis lues par le plan du jour, sans connaître l'effectif`() =
        runTest {
            with(HusbandryFixture.create()) {
                val bowl =
                    base.units
                        .add(farm.id, "bol")
                        .id.value
                val quantities = listOf(FeedQuantity.Units(3, bowl), FeedQuantity.Grams(400))
                base.feeding.save(
                    farm.id,
                    tank.id,
                    FeedingMode.OwnQuantities,
                    FeedingChoices(listOf(seven, noon), ownQuantities = listOf(seven, noon).zip(quantities).toMap()),
                )
                val batch = start(null)
                val request =
                    MealPlanRequest(TODAY, fishCount = null, weightG = null, feeding = read(stored()), history = batch.events().fedMeals())
                val plan = MealPlanner(RealSpeciesPack.parameters).plan(request)
                assertEquals(listOf(seven, noon), plan.meals.map { it.time })
                assertEquals(quantities.map { Reading.Known(it) }, plan.meals.map { it.quantity })
            }
        }

    @Test
    fun `chaque réglage se relit tel quel, et survit à un changement de méthode`() =
        runTest {
            with(HusbandryFixture.create()) {
                val bowl =
                    base.units
                        .add(farm.id, "bol")
                        .id.value
                val choices =
                    FeedingChoices(
                        times = listOf(LocalTime(6, 30), noon),
                        pace = FeedingPace.Economy,
                        table = RationTable.Field,
                        ownPct = 2.5,
                        ownQuantities = mapOf(LocalTime(6, 30) to FeedQuantity.Units(1, bowl), noon to FeedQuantity.Grams(0)),
                        overReference = OverReferenceSettings(false, ExactDecimal.parse("30.5"), 4),
                    )
                for (mode in FeedingMode.entries) {
                    base.feeding.save(farm.id, tank.id, mode, choices)
                    assertEquals(mode, stored().feedingMode)
                    assertEquals(choices, base.feeding.choices(farm.id, tank.id))
                    assertEquals(choices.feeding(mode, RealSpeciesPack.parameters.meals), read(stored()))
                }
                assertEquals(1, base.count("tank_feeding"))
            }
        }

    @Test
    fun `seul ce qui change part au serveur`() =
        runTest {
            with(HusbandryFixture.create()) {
                val sent = outbox().size
                val choices = FeedingChoices(listOf(seven), ownPct = 3.0)
                base.feeding.save(farm.id, tank.id, FeedingMode.OwnPercent, choices)
                base.feeding.save(farm.id, tank.id, FeedingMode.OwnPercent, choices)
                base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, choices)
                val lines = outbox().drop(sent)
                assertEquals(listOf("tank_feeding", "tank", "tank"), lines.map { it.entityType })
                val payload = Json.parseToJsonElement(lines.first().payload).jsonObject
                assertEquals(tank.id.value, lines.first().entityId)
                assertEquals("[\"07:00\"]", payload.getValue("times").toString())
                assertEquals("3.0", payload.getValue("ownPct").toString())
            }
        }

    @Test
    fun `une méthode sans son réglage, ou une unité inconnue, est refusée et rien ne change`() =
        runTest {
            with(HusbandryFixture.create()) {
                val sent = outbox()
                assertRefused(HusbandryRefusal.IncompleteFeeding) {
                    base.feeding.save(farm.id, tank.id, FeedingMode.OwnPercent, FeedingChoices(listOf(seven)))
                }
                val unknown = FeedingChoices(listOf(seven), ownQuantities = mapOf(seven to FeedQuantity.Units(1, "ailleurs")))
                assertRefused(HusbandryRefusal.UnknownUnit) { base.feeding.save(farm.id, tank.id, FeedingMode.OwnQuantities, unknown) }
                assertRefused(HusbandryRefusal.IncompleteFeeding) {
                    base.tanks.add(farm.id, TankDraft("Bac 2", TankType.Tarp, TankShape.Known(4_000), FeedingMode.OwnPercent))
                }
                assertEquals(FeedingMode.Satiety, stored().feedingMode)
                assertEquals(sent, outbox())
            }
        }

    @Test
    fun `les paramètres de la ferme n'activent une méthode que si elle est réglée`() =
        runTest {
            with(HusbandryFixture.create()) {
                fun corrected(mode: FeedingMode) =
                    FarmDraft(
                        farm.name,
                        farm.countryCode,
                        farm.timeZone,
                        speciesId = "clarias-gariepinus",
                        cycleStarted = false,
                        measuringBoxGrams = null,
                        tanks = listOf(TankDraft(tank.name, tank.type, tank.shape, mode, tank.id)),
                    )
                assertRefused(HusbandryRefusal.IncompleteFeeding) { base.correction.correct(farm.id, corrected(FeedingMode.OwnPercent)) }
                base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, FeedingChoices(ownPct = 3.0))
                base.correction.correct(farm.id, corrected(FeedingMode.OwnPercent))
                assertEquals(3.0, read(stored()).ownPct)
                assertEquals(FeedingMode.OwnPercent, read(stored()).mode)
            }
        }

    @Test
    fun `sans table choisie, le bac suit la proposition de l'app, une table choisie reste, même si c'est elle`() =
        runTest {
            with(HusbandryFixture.create()) {
                val proposed = TankFeeding(FeedingMode.Calculated).table
                base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, FeedingChoices(ownPct = 3.0))
                assertNull(base.feeding.choices(farm.id, tank.id).table)
                assertEquals(proposed, read(stored()).table)
                val payload = Json.parseToJsonElement(outbox().last { it.entityType == "tank_feeding" }.payload).jsonObject
                assertEquals(JsonNull, payload.getValue("rationTable"))

                for (table in RationTable.entries) {
                    base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, FeedingChoices(table = table))
                    assertEquals(table, base.feeding.choices(farm.id, tank.id).table)
                    assertEquals(table, read(stored()).table)
                }
                base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, FeedingChoices())
                assertNull(base.feeding.choices(farm.id, tank.id).table)
            }
        }
}
