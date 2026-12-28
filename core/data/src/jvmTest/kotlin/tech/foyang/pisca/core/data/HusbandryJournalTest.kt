package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.meal
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchTotals
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.MealReference
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/** Le journal d'un lot : ajout seul, événements inverses, totaux, refus (ADR-006 §1 et §4). */
class HusbandryJournalTest {
    /** Un exemplaire de chaque nature d'événement ; [EntryKind.entries] garantit qu'aucune n'est oubliée. La clôture a ses tests. */
    private suspend fun HusbandryFixture.oneOfEach(batch: Batch): List<HusbandryEntry> {
        val fedId = batch.record(meal(FeedQuantity.Grams(700), rank = 4)).id
        val rich = meal(FeedQuantity.Grams(500))
        val money = Money(19_500, CurrencyCode.XAF)
        return listOf(
            rich.copy(meal = rich.meal.copy(pace = FeedingPace.Economy), feedId = "6mm", reference = MealReference(480, "2.5.0")),
            HusbandryEntry.Appetite(fedId, Appetite.AteFast),
            HusbandryEntry.Deaths(2, "low_oxygen"),
            HusbandryEntry.Sale(10, 6_000, money),
            HusbandryEntry.Weighing(WeighingSample.Together(10, 6_100)),
            HusbandryEntry.Weighing(WeighingSample.OneByOne(listOf(580, 610, 640))),
            HusbandryEntry.Weighing(WeighingSample.Estimated(600)),
            HusbandryEntry.Count(250),
            HusbandryEntry.Count(120, partial = true),
            HusbandryEntry.StockDeclared(150L..200L),
            HusbandryEntry.StockDeclared(null),
            HusbandryEntry.OpeningCosts(9, money, Money(63_500, CurrencyCode.XAF)),
        ).also { entries -> assertEquals(EntryKind.entries.toSet() - EntryKind.Closure, entries.map { it.kind }.toSet()) }
    }

    @Test
    fun `chaque événement se relit tel qu'il a été écrit, puis s'annule sans être effacé`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val entries = oneOfEach(batch)
                val before = batch.totals()
                for (entry in entries) {
                    val table = entry.kind.code
                    val rows = base.count(table)
                    val written = base.journal.record(farm.id, batch.id, entry, source = RecordSource.Takeover)
                    val read = batch.events().single { it.id == written.id }
                    assertEquals(written, read)
                    assertEquals(entry, read.entry)

                    base.journal.reverse(farm.id, batch.id, read)
                    assertEquals(read.copy(reversed = true), batch.events().single { it.id == written.id })
                    assertEquals(rows + 2, base.count(table), "l'original et son inverse restent dans $table")
                    assertEquals(before, batch.totals(), "totaux après annulation de $entry")
                    assertRefused(HusbandryRefusal.UnknownEvent) { base.journal.reverse(farm.id, batch.id, read) }
                }
            }
        }

    @Test
    fun `chaque écriture part dans l'outbox, et une panne de l'outbox annule tout`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val entries = oneOfEach(batch)
                val scope = "farm:${farm.id.value}"
                for (entry in entries) {
                    val event = base.journal.record(farm.id, batch.id, entry, source = RecordSource.Takeover)
                    val sent =
                        base.db
                            .outboxDao()
                            .forScope(scope)
                            .last()
                    assertEquals(listOf(entry.kind.code, event.id.value, "insert-event"), listOf(sent.entityType, sent.entityId, sent.kind))
                    assertEquals(
                        batch.id.value,
                        Json
                            .parseToJsonElement(sent.payload)
                            .jsonObject
                            .getValue("batchId")
                            .jsonPrimitive.content,
                    )
                    base.journal.reverse(farm.id, batch.id, event)
                }
                val totals = batch.totals()
                val counts = entries.associate { it.kind.code to base.count(it.kind.code) }
                base.exec("CREATE TRIGGER coupure BEFORE INSERT ON outbox BEGIN SELECT RAISE(ABORT, 'coupure'); END")
                for (entry in entries) assertFails { base.journal.record(farm.id, batch.id, entry, source = RecordSource.Takeover) }
                assertEquals(counts, entries.associate { it.kind.code to base.count(it.kind.code) })
                assertEquals(totals, batch.totals())
            }
        }

    @Test
    fun `un repas en unités sans poids n'a pas de grammes, ni en base ni dans l'outbox`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val bowl = base.units.add(farm.id, " bol ")
                assertEquals(listOf("bol"), base.units.units(farm.id).map { it.name })
                val fed = batch.record(meal(FeedQuantity.Units(3, bowl.id.value)))

                val row =
                    base.db
                        .husbandryDao()
                        .meals(farm.id.value, batch.id.value)
                        .single()
                assertEquals(
                    listOf<Any?>(null, 3L, bowl.id.value, 1, 4),
                    listOf(row.grams, row.halfUnits, row.unitId, row.rank, row.mealsOfDay),
                )
                val sent =
                    Json
                        .parseToJsonElement(
                            base.db
                                .outboxDao()
                                .forScope("farm:${farm.id.value}")
                                .last()
                                .payload,
                        ).jsonObject
                assertEquals(JsonNull, sent.getValue("grams"))
                assertEquals(BatchTotals(mealsWithoutGrams = 1), batch.totals())

                // Le poids d'aujourd'hui ne vaut pas pour le repas de ce matin, sauf si l'éleveur l'applique au passé.
                val later = UnitWeight(bowl.id.value, 180, LocalDateTime(TODAY, LocalTime(12, 0)))
                val first = base.units.weigh(farm.id, later)
                assertEquals(BatchTotals(mealsWithoutGrams = 1), batch.totals())
                val past = base.units.weigh(farm.id, later.copy(appliesToPast = true))
                assertEquals(BatchTotals(fedG = 270), batch.totals())
                assertEquals(
                    row,
                    base.db
                        .husbandryDao()
                        .meals(farm.id.value, batch.id.value)
                        .single(),
                )

                base.units.reverseWeight(farm.id, past)
                assertEquals(BatchTotals(mealsWithoutGrams = 1), batch.totals())
                assertEquals(listOf(later), base.units.weights(farm.id))
                assertRefused(HusbandryRefusal.UnknownEvent) { base.units.reverseWeight(farm.id, past) }
                base.units.reverseWeight(farm.id, first)
                base.journal.reverse(farm.id, batch.id, fed)
                assertEquals(BatchTotals(), batch.totals())
            }
        }

    @Test
    fun `les totaux reconstruits depuis les événements sont ceux tenus au fil de l'eau`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val bowl =
                    base.units
                        .add(farm.id, "bol")
                        .id.value
                val bucket =
                    base.units
                        .add(farm.id, "seau")
                        .id.value
                batch.record(meal(FeedQuantity.Units(5, bowl), 1))
                base.units.weigh(farm.id, UnitWeight(bowl, 175, LocalDateTime(TODAY, LocalTime(6, 0))))
                batch.record(meal(FeedQuantity.Units(3, bowl), 2))
                batch.record(meal(FeedQuantity.Units(1, bucket), 3))
                val wrong = batch.record(meal(FeedQuantity.Grams(9_999), 4))
                base.journal.reverse(farm.id, batch.id, wrong)
                batch.record(meal(FeedQuantity.Grams(400), 4))
                batch.record(HusbandryEntry.Deaths(7))
                batch.record(HusbandryEntry.Sale(20))
                base.journal.record(farm.id, batch.id, HusbandryEntry.Sale(null, 3_000), source = RecordSource.Takeover)

                // 5 × 175 / 2 = 437,5 et 3 × 175 / 2 = 262,5, demi vers le haut, plus 400.
                val expected = BatchTotals(deaths = 7, sold = 20, salesWithoutCount = 1, fedG = 438 + 263 + 400, mealsWithoutGrams = 1)
                assertEquals(expected, batch.totals())
                base.projections.rebuild(farm.id)
                assertEquals(expected, batch.totals())
                base.exec("UPDATE batch_totals SET deaths = 99, fedG = 0, sold = 1, mealsWithoutGrams = 5, salesWithoutCount = 0")
                base.projections.rebuild(farm.id)
                assertEquals(expected, batch.totals())
            }
        }

    @Test
    fun `le journal se lit par l'heure du geste, puis par l'ordre d'écriture, même si l'horloge recule`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val now = base.clock.now()
                base.journal.record(farm.id, batch.id, HusbandryEntry.Count(100))
                base.journal.record(farm.id, batch.id, HusbandryEntry.Sale(30))
                assertEquals(70, batch.fish(), "vendus après le comptage, au même instant")
                base.clock.advance((-3).hours)
                batch.record(HusbandryEntry.Deaths(9))
                assertEquals(listOf(9L), batch.events().take(1).map { (it.entry as HusbandryEntry.Deaths).count })
                assertEquals(70, batch.fish(), "des morts d'avant le comptage n'en sortent pas")
                base.clock.set(now)
                base.journal.record(farm.id, batch.id, HusbandryEntry.Deaths(5), now - 1.days)
                assertEquals(LocalDate(2027, 1, 10), batch.events().first().date)
                assertEquals(70, batch.fish())
            }
        }

    @Test
    fun `le jour est celui de la ferme, pas celui d'UTC`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                // 23 h 30 UTC le 10 : déjà le 11 à Douala.
                val late =
                    base.journal.record(
                        farm.id,
                        batch.id,
                        HusbandryEntry.Deaths(1),
                        kotlin.time.Instant.parse("2027-01-10T23:30:00Z"),
                    )
                assertEquals(TODAY, late.date)
            }
        }

    @Test
    fun `un lot garde l'espèce de sa ferme, même quand la ferme en change`() =
        runTest {
            with(HusbandryFixture.create()) {
                suspend fun farmTurnsTo(speciesId: String) =
                    base.correction.correct(
                        farm.id,
                        FarmDraft(
                            farm.name,
                            farm.countryCode,
                            farm.timeZone,
                            speciesId = speciesId,
                            cycleStarted = false,
                            measuringBoxGrams = null,
                            tanks = listOf(TankDraft(tank.name, tank.type, tank.shape, tank.feedingMode, tank.id)),
                        ),
                    )
                farmTurnsTo("clarias-gariepinus")
                val first = start()
                assertEquals("clarias-gariepinus", first.speciesId)
                farmTurnsTo("volaille")
                assertEquals("clarias-gariepinus", base.batches.batch(farm.id, first.id)?.speciesId)
                base.batches.close(farm.id, first.id)
                val second = start()
                assertEquals(listOf("clarias-gariepinus", "volaille"), base.batches.batches(farm.id).map { it.speciesId })
                assertEquals("volaille", second.speciesId)
            }
        }

    @Test
    fun `un bac qui porte un lot ne se retire pas de la ferme, un bac vide si`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val empty = base.tanks.add(farm.id, TankDraft("Bac 2", TankType.Tarp, TankShape.Known(4_000)))

                fun keeping(kept: Tank) =
                    FarmDraft(
                        farm.name,
                        farm.countryCode,
                        farm.timeZone,
                        speciesId = "clarias-gariepinus",
                        cycleStarted = false,
                        measuringBoxGrams = null,
                        tanks = listOf(TankDraft(kept.name, kept.type, kept.shape, kept.feedingMode, kept.id)),
                    )
                assertRefused(HusbandryRefusal.TankOccupied) { base.correction.correct(farm.id, keeping(empty)) }
                base.batches.close(farm.id, batch.id)
                assertRefused(HusbandryRefusal.TankHasHistory) { base.correction.correct(farm.id, keeping(empty)) }
                assertEquals(listOf(tank, empty), base.tanks.tanks(farm.id))
                base.correction.correct(farm.id, keeping(tank))
                assertEquals(listOf(tank), base.tanks.tanks(farm.id))
                assertEquals(300, batch.fish())
            }
        }

    @Test
    fun `ce qui est impossible est refusé et n'écrit rien`() =
        runTest {
            with(HusbandryFixture.create()) {
                assertRefused(HusbandryRefusal.UnknownTank) { base.batches.start(farm.id, draft().copy(tankId = TankId.new())) }
                assertRefused(
                    HusbandryRefusal.InTheFuture,
                ) { base.batches.start(farm.id, draft().copy(stockedOn = LocalDate(2027, 1, 12))) }
                val batch = start()
                assertRefused(HusbandryRefusal.TankOccupied) { start() }
                val death = HusbandryEntry.Deaths(1)
                val now = base.clock.now()
                assertRefused(HusbandryRefusal.UnknownBatch) { base.journal.record(farm.id, BatchId.new(), death) }
                assertRefused(HusbandryRefusal.InTheFuture) { base.journal.record(farm.id, batch.id, death, now + 1.hours) }
                assertRefused(HusbandryRefusal.BeforeStocking) { base.journal.record(farm.id, batch.id, death, now - 11.days) }
                assertRefused(HusbandryRefusal.InTheFuture) { batch.record(meal(FeedQuantity.Grams(5), date = LocalDate(2027, 1, 12))) }
                assertRefused(HusbandryRefusal.BeforeStocking) { batch.record(meal(FeedQuantity.Grams(5), date = LocalDate(2026, 12, 31))) }
                assertRefused(HusbandryRefusal.UnknownUnit) { batch.record(meal(FeedQuantity.Units(2, PiscaId.new().value))) }
                assertRefused(HusbandryRefusal.UnknownUnit) {
                    base.units.weigh(farm.id, UnitWeight(PiscaId.new().value, 180, LocalDateTime(TODAY, LocalTime(6, 0))))
                }
                assertRefused(HusbandryRefusal.UnknownEvent) { batch.record(HusbandryEntry.Appetite(PiscaId.new(), Appetite.Refused)) }
                assertFailsWith<IllegalArgumentException> { batch.record(HusbandryEntry.Sale(1, total = Money(1, CurrencyCode.XAF))) }
                assertFailsWith<IllegalArgumentException> { batch.record(HusbandryEntry.Sale(null, 3_000)) }
                assertEquals(emptyList(), batch.events())
                assertEquals(1, base.count("batch"))
            }
        }

    @Test
    fun `un repas se marque une fois par lot, jour et rang, même si le nombre de repas du jour a changé`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val fed = meal(FeedQuantity.Grams(500))
                batch.record(fed)
                val replanned = fed.copy(meal = fed.meal.copy(slot = MealSlot(1, 2)))
                assertRefused(HusbandryRefusal.MealAlreadyFed) { batch.record(replanned) }
                batch.record(fed.copy(meal = fed.meal.copy(slot = MealSlot(2, 2))))
                // Le même rang dans un autre lot est un autre repas.
                val other = base.tanks.add(farm.id, TankDraft("Bac 2", TankType.Tarp, TankShape.Known(4_000)))
                base.batches.start(farm.id, draft().copy(tankId = other.id)).record(fed)
                assertEquals(3, base.count("meal_event"))
            }
        }

    @Test
    fun `le jour d'un repas est celui de la ferme - le 12 commence à 23 h UTC le 11`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val tomorrow = meal(FeedQuantity.Grams(500), date = LocalDate(2027, 1, 12))
                base.clock.set(kotlin.time.Instant.parse("2027-01-11T22:59:00Z"))
                assertRefused(HusbandryRefusal.InTheFuture) { batch.record(tomorrow) }
                base.clock.set(kotlin.time.Instant.parse("2027-01-11T23:00:00Z"))
                assertEquals(LocalDate(2027, 1, 12), batch.record(tomorrow).date)
            }
        }

    @Test
    fun `un repas déjà marqué ne se marque pas deux fois, sauf après son annulation`() =
        runTest {
            with(HusbandryFixture.create()) {
                val batch = start()
                val fed = batch.record(meal(FeedQuantity.Grams(500)))
                assertRefused(HusbandryRefusal.MealAlreadyFed) { batch.record(meal(FeedQuantity.Grams(600))) }
                batch.record(meal(FeedQuantity.Grams(500), date = LocalDate(2027, 1, 10)))
                base.journal.reverse(farm.id, batch.id, fed)
                batch.record(meal(FeedQuantity.Grams(600)))
                assertEquals(1_100, batch.totals().fedG)
            }
        }
}
