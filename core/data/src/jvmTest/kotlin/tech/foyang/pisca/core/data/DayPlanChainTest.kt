package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealBasis
import tech.foyang.pisca.core.domain.engine.meal.MealPlanSignal
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.StockSignal
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.DayPlan
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.MealReference
import tech.foyang.pisca.core.domain.husbandry.ReadDayPlan
import tech.foyang.pisca.core.domain.husbandry.RecordSale
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadTankFeeding
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

/** De la base vide au plan du jour, au geste « Nourri », puis au plan du lendemain : aucune doublure. */
class DayPlanChainTest {
    private val tomorrow = LocalDate(2027, 1, 12)

    private suspend fun HusbandryFixture.day(
        batch: Batch,
        today: LocalDate = TODAY,
    ): DayPlan {
        val read = ReadDayPlan(base.journal, ReadTankFeeding(base.feeding, RealSpeciesPack.parameters.meals), RealSpeciesPack.parameters)
        return read(base.tanks.tanks(farm.id).single(), batch, today)
    }

    private suspend fun HusbandryFixture.feed(
        day: DayPlan,
        rank: Int,
        grams: Long? = null,
    ) = MarkFed(base.journal)(day, day.meals[rank - 1], grams?.let { FeedQuantity.Grams(it) })

    private fun hours(vararg hours: Int) = FeedingChoices(hours.map { LocalTime(it, 0) })

    private fun DayPlan.quantities() = meals.map { it.planned.quantity }

    private suspend fun HusbandryFixture.weighed(count: Long? = 300): Batch =
        start(count).also { it.record(HusbandryEntry.Weighing(WeighingSample.Together(10, 6_000))) }

    @Test
    fun `le premier jour propose la référence, un tap l'enregistre, le lendemain reprend ce qui a été donné`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                val first = day(batch)
                assertEquals(listOf(7, 11, 15, 19), first.meals.map { it.planned.time.hour })
                assertEquals(setOf(MealBasis.ReferenceToAdjust), first.meals.map { it.planned.basis }.toSet())
                assertEquals(EstimateBasis.Weighing to 600.0, first.weight.basis to first.weight.centralG)
                assertEquals(setOf(MealPlanSignal.AssumedTemperature), first.plan.signals)

                val proposed = first.meals[0].planned
                val fed = feed(first, 1)
                val entry = fed.entry as HusbandryEntry.Meal
                assertEquals(proposed.quantity, Reading.Known(entry.meal.quantity))
                assertEquals(MealReference((proposed.referenceG as Reading.Known).value, first.plan.packVersion), entry.reference)
                feed(first, 2, 900)

                val after = day(batch)
                assertEquals(listOf(fed.id, null), listOf(after.meals[0].fed?.id, after.meals[2].fed?.id))
                assertRefused(HusbandryRefusal.MealAlreadyFed) { feed(after, 1) }

                base.clock.set(base.clock.now() + 1.days)
                val next = day(batch, tomorrow)
                assertEquals(Reading.Known(FeedQuantity.Grams(900)), next.meals[1].planned.quantity)
                assertEquals(MealBasis.SameMeal(TODAY), next.meals[1].planned.basis)
                assertNull(next.meals[1].fed)
            }
        }

    @Test
    fun `« Nourri » défait rend le repas, avec son appétit, et se redonne`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                val fed = feed(day(batch), 1, 500)
                batch.record(HusbandryEntry.Appetite(fed.id, Appetite.Refused))
                assertEquals(Appetite.Refused, day(batch).meals[0].appetite)
                assertEquals(setOf(MealPlanSignal.AssumedTemperature, MealPlanSignal.RefusedToday), day(batch).plan.signals)

                base.journal.reverse(farm.id, batch.id, fed)
                val undone = day(batch)
                assertEquals(null to null, undone.meals[0].let { it.fed to it.appetite })
                assertEquals(setOf(MealPlanSignal.AssumedTemperature), undone.plan.signals)
                assertEquals(
                    500,
                    (feed(undone, 1, 500).entry as HusbandryEntry.Meal).meal.quantity.let { (it as FeedQuantity.Grams).grams },
                )
            }
        }

    @Test
    fun `des heures déplacées dans la journée ne cassent pas le plan, et aucun repas donné ne disparaît`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                base.feeding.save(farm.id, tank.id, FeedingMode.Satiety, hours(7, 18))
                feed(day(batch), 1, 500)
                // 7 h devient le deuxième repas : même heure qu'un repas donné, autre rang.
                base.feeding.save(farm.id, tank.id, FeedingMode.Satiety, hours(6, 7, 18))
                val moved = feed(day(batch), 2, 400)
                val three = day(batch)
                assertEquals(listOf(true, true, false), three.meals.map { it.fed != null })
                assertEquals(emptyList(), three.outsidePlan)

                base.feeding.save(farm.id, tank.id, FeedingMode.Satiety, hours(6))
                val one = day(batch)
                assertEquals(listOf(MealSlot(1, 1)), one.meals.map { it.slot })
                assertEquals(listOf(moved.id), one.outsidePlan.map { it.id })
            }
        }

    @Test
    fun `sans effectif, « À satiété » attend une quantité et retient celle qu'on lui donne`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start(null)
                val day = day(batch)
                assertEquals(EstimateBasis.Curve, day.weight.basis)
                assertRefused(HusbandryRefusal.NoQuantity) { feed(day, 1) }
                assertRefused(HusbandryRefusal.NoQuantity) { feed(day, 1, 0) }
                assertNull((feed(day, 1, 700).entry as HusbandryEntry.Meal).reference)
                base.clock.set(base.clock.now() + 1.days)
                assertEquals(Reading.Known(FeedQuantity.Grams(700)), day(batch, tomorrow).meals[0].planned.quantity)
            }
        }

    @Test
    fun `un comptage change la ration calculée du jour`() =
        runTest {
            with(HusbandryFixture.create()) {
                base.feeding.save(farm.id, tank.id, FeedingMode.Calculated, hours(8, 17))
                val batch = weighed()
                val full = day(batch).quantities()
                batch.record(HusbandryEntry.Count(150))
                val half = day(batch).quantities()

                fun grams(readings: List<Reading<FeedQuantity>>) =
                    readings.sumOf { ((it as Reading.Known).value as FeedQuantity.Grams).grams }
                assertEquals(grams(full) / 2.0, grams(half).toDouble(), 2.0)
                assertEquals(FeedingMode.Calculated, (feed(day(batch), 1).entry as HusbandryEntry.Meal).meal.mode)
            }
        }

    @Test
    fun `le poids dit à la mise en charge change la ration du jour, jusqu'à la première pesée`() =
        runTest {
            suspend fun HusbandryFixture.started(stockedWeightG: Long?): Batch =
                base.batches.start(farm.id, draft().copy(stockedWeightG = stockedWeightG))

            suspend fun reference(stockedWeightG: Long?): Long =
                with(HusbandryFixture.create()) {
                    val day = day(started(stockedWeightG))
                    assertEquals(EstimateBasis.Curve, day.weight.basis)
                    (day.plan.referenceG as Reading.Known).value
                }
            val silent = reference(null)
            assertTrue(reference(15) > silent)
            assertTrue(reference(4) < silent)

            with(HusbandryFixture.create()) {
                val batch = started(15)
                batch.record(HusbandryEntry.Weighing(WeighingSample.Together(10, 600)))
                assertEquals(EstimateBasis.Weighing to 60.0, day(batch).weight.let { it.basis to it.centralG })
            }
        }

    @Test
    fun `une horloge qui recule avant la dernière pesée n'empêche pas de lire la journée`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                assertEquals(600.0, day(batch, LocalDate(2027, 1, 5)).weight.centralG)
                assertEquals(600.0, day(batch, LocalDate(2026, 12, 1)).weight.centralG)
            }
        }

    @Test
    fun `un lot ne se lit pas avec le bac d'un autre`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                val elsewhere = batch.copy(details = batch.details.copy(tankId = TankId.new()))
                assertFailsWith<IllegalArgumentException> { day(elsewhere) }
            }
        }

    @Test
    fun `la dernière pesée compte, et un appétit annulé rend le précédent`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                batch.record(HusbandryEntry.Weighing(WeighingSample.Together(10, 7_000)))
                assertEquals(700.0, day(batch).weight.centralG)

                val fed = feed(day(batch), 1, 500)
                batch.record(HusbandryEntry.Appetite(fed.id, Appetite.AteFast))
                val mistake = batch.record(HusbandryEntry.Appetite(fed.id, Appetite.Refused))
                base.journal.reverse(farm.id, batch.id, mistake)
                assertEquals(Appetite.AteFast, day(batch).meals[0].appetite)
                assertEquals(setOf(MealPlanSignal.AssumedTemperature), day(batch).plan.signals)
            }
        }

    @Test
    fun `une vente au kilo sans nombre s'enregistre avec un nombre estimé, et l'effectif reste estimé`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = weighed()
                val sell = RecordSale(base.journal)
                val morning = day(batch)
                // 24 700 g à 600 g pièce : 41,2 poissons.
                assertEquals(listOf(41L, 1L), listOf(24_700L, 200L).map { sell.proposedCount(morning, it) })
                assertFailsWith<IllegalArgumentException> { sell.proposedCount(morning, 0) }

                val estimated = sell(morning, 24_700)
                assertEquals(HusbandryEntry.Sale(41, 24_700, countEstimated = true), estimated.entry)
                val after = day(batch).stock as StockReading.Known
                assertEquals(259, after.estimate.fish.value)
                assertEquals(setOf(StockSignal.EstimatedSale), after.estimate.signals)
                val sent =
                    base.db
                        .outboxDao()
                        .forScope("farm:${farm.id.value}")
                        .last { it.entityType == "sale_event" }
                assertEquals(
                    "true",
                    Json
                        .parseToJsonElement(sent.payload)
                        .jsonObject
                        .getValue("countEstimated")
                        .toString(),
                )

                base.journal.reverse(farm.id, batch.id, estimated)
                assertEquals(emptySet(), (day(batch).stock as StockReading.Known).estimate.signals)

                // Le même nombre, mais donné par l'éleveur : il fait foi.
                val counted = sell(day(batch), 24_700, 41)
                assertEquals(HusbandryEntry.Sale(41, 24_700), counted.entry)
                assertEquals(emptySet(), (day(batch).stock as StockReading.Known).estimate.signals)
            }
        }
}
