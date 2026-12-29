package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.meal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.BatchRemainder
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.ReadDayPlan
import tech.foyang.pisca.core.domain.tank.ReadTankFeeding
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days

/** Clôture d'un lot et réouverture tracée (US-13, sans bilan ni transfert). */
class BatchClosureTest {
    @Test
    fun `un lot clôturé se consulte, libère son bac et refuse toute écriture`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val fed = batch.record(meal(FeedQuantity.Grams(500)))
                val events = batch.events()
                val totals = batch.totals()

                val closed = base.batches.close(farm.id, batch.id, BatchRemainder.SoldOut)
                assertEquals(batch.copy(closedOn = TODAY), closed)
                assertEquals(closed, base.batches.batch(farm.id, batch.id))
                assertEquals(events, closed.events().filterNot { it.entry is HusbandryEntry.Closure })
                assertEquals(totals, closed.totals())

                assertRefused(HusbandryRefusal.BatchClosed) { closed.record(HusbandryEntry.Deaths(1)) }
                assertRefused(HusbandryRefusal.BatchClosed) { base.journal.reverse(farm.id, batch.id, fed) }
                assertRefused(HusbandryRefusal.BatchClosed) { base.batches.close(farm.id, batch.id) }
                assertEquals(1, base.count("closure_event"))

                val next = start()
                assertEquals(listOf(closed, next), base.batches.batches(farm.id))
                assertRefused(HusbandryRefusal.TankOccupied) { start() }
            }
        }

    @Test
    fun `la réouverture garde la trace de la clôture, et le lot accepte de nouveau des écritures`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                assertRefused(HusbandryRefusal.BatchNotClosed) { base.batches.reopen(farm.id, batch.id) }
                base.batches.close(farm.id, batch.id, BatchRemainder.Lost)
                assertEquals(batch, base.batches.reopen(farm.id, batch.id))
                assertEquals(batch, base.batches.batch(farm.id, batch.id))
                batch.record(HusbandryEntry.Deaths(1))

                base.clock.set(base.clock.now() + 1.days)
                val again = base.batches.close(farm.id, batch.id)
                assertEquals(LocalDate(2027, 1, 12), again.closedOn)
                val trace = base.journal.events(farm.id, batch.id, setOf(EntryKind.Closure))
                assertEquals(
                    listOf(BatchRemainder.Lost to true, null to false),
                    trace.map {
                        (it.entry as HusbandryEntry.Closure).remainder to
                            it.reversed
                    },
                )

                val sent =
                    base.db
                        .outboxDao()
                        .forScope("farm:${farm.id.value}")
                        .filter { it.entityType == "closure_event" }
                        .map { Json.parseToJsonElement(it.payload).jsonObject }
                assertEquals(listOf(JsonPrimitive("lost"), JsonPrimitive("lost")), sent.take(2).map { it["remainder"] })
                assertEquals(JsonPrimitive(trace.first().id.value), sent[1]["reversesId"])
                assertEquals(3, sent.size)
            }
        }

    @Test
    fun `la réouverture est refusée si le bac porte un autre lot, et redevient possible quand il est clôturé`() =
        runTest {
            with(HusbandryFixture.create()) {
                val first = start()
                base.batches.close(farm.id, first.id)
                val second = start()
                assertRefused(HusbandryRefusal.TankOccupied) { base.batches.reopen(farm.id, first.id) }
                assertEquals(TODAY, base.batches.batch(farm.id, first.id)?.closedOn)
                base.batches.close(farm.id, second.id)
                assertNull(base.batches.reopen(farm.id, first.id).closedOn)
            }
        }

    @Test
    fun `un effectif inconnu ou positif se clôture, sans être remis à zéro ni vieillir après`() =
        runTest {
            with(HusbandryFixture.create()) {
                val unknown = start(null)
                assertEquals(TODAY, base.batches.close(farm.id, unknown.id).closedOn)
                assertEquals(StockReading.Unknown(null), unknown.stock())

                val positive = start(300)
                val before = positive.stock()
                val closed = base.batches.close(farm.id, positive.id)
                assertEquals(before, closed.stock())
                assertEquals(before, closed.stock(LocalDate(2027, 6, 1)))
            }
        }

    @Test
    fun `un lot clôturé n'a plus de repas du jour, et sa clôture ne passe pas par le journal`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val closed = base.batches.close(farm.id, batch.id)
                val read =
                    ReadDayPlan(base.journal, ReadTankFeeding(base.feeding, RealSpeciesPack.parameters.meals), RealSpeciesPack.parameters)
                assertFailsWith<IllegalArgumentException> { read(tank, closed, TODAY) }
                val open = start()
                assertFailsWith<IllegalArgumentException> { open.record(HusbandryEntry.Closure()) }
                assertEquals(1, base.count("closure_event"))
            }
        }

    @Test
    fun `clôturer et rouvrir plusieurs fois à la même heure laisse l'état du dernier geste`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val remainders = listOf(BatchRemainder.Lost, null, BatchRemainder.SoldOut)
                for ((index, remainder) in remainders.withIndex()) {
                    assertEquals(TODAY, base.batches.close(farm.id, batch.id, remainder).closedOn)
                    assertEquals(TODAY, base.batches.batch(farm.id, batch.id)?.closedOn)
                    base.batches.reopen(farm.id, batch.id)
                    assertNull(base.batches.batch(farm.id, batch.id)?.closedOn, "réouverture ${index + 1}")
                }
                base.batches.close(farm.id, batch.id)
                assertEquals(TODAY, base.batches.batch(farm.id, batch.id)?.closedOn)
                val trace = base.journal.events(farm.id, batch.id, setOf(EntryKind.Closure))
                assertEquals(1, trace.map { it.at }.toSet().size)
                assertEquals(remainders + null, trace.map { (it.entry as HusbandryEntry.Closure).remainder })
                assertEquals(listOf(true, true, true, false), trace.map { it.reversed })
            }
        }

    @Test
    fun `les totaux d'un lot clôturé se recalculent à l'identique depuis le journal`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                batch.record(meal(FeedQuantity.Grams(500)))
                batch.record(HusbandryEntry.Deaths(2))
                batch.record(HusbandryEntry.Sale(10))
                val before = batch.totals()
                base.batches.close(farm.id, batch.id)
                base.batches.reopen(farm.id, batch.id)
                base.batches.close(farm.id, batch.id, BatchRemainder.Lost)
                assertEquals(before, batch.totals())
                base.exec("UPDATE batch_totals SET deaths = 99, sold = 99, fedG = 99")
                base.projections.rebuild(farm.id)
                assertEquals(before, batch.totals())
            }
        }

    @Test
    fun `une panne de l'outbox annule la clôture comme la réouverture`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val cut = "CREATE TRIGGER coupure BEFORE INSERT ON outbox BEGIN SELECT RAISE(ABORT, 'coupure'); END"
                base.exec(cut)
                assertFails { base.batches.close(farm.id, batch.id) }
                assertEquals(batch, base.batches.batch(farm.id, batch.id))
                base.exec("DROP TRIGGER coupure")
                val closed = base.batches.close(farm.id, batch.id)
                base.exec(cut)
                assertFails { base.batches.reopen(farm.id, batch.id) }
                assertEquals(closed, base.batches.batch(farm.id, batch.id))
                assertEquals(1, base.count("closure_event"))
            }
        }
}
