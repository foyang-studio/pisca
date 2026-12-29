package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.Party
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Test de comportement de l'isolation entre fermes (ADR-015 §1, CA-100.3). Deux fermes remplies ;
 * chaque lecture de DAO qui prend `farmId` est appelée pour la ferme A, et aucune ligne de la ferme B
 * ne revient. La garde Konsist exige que toute lecture nouvelle de ce genre soit appelée ici.
 */
class FarmIsolationTest {
    private val base = TestBase()

    private class TwoFarms(
        val a: Farm,
        val b: Farm,
        val shared: Party,
        val onlyA: Party,
        val onlyB: Party,
        val tankA: Tank,
        val tankB: Tank,
    )

    private suspend fun twoFarms(): TwoFarms {
        val a = base.farms.create("Ferme A", "CM", "Africa/Douala")
        val b = base.farms.create("Ferme B", "CM", "Africa/Douala")
        val shared = base.parties.add(a.id, "Mama Ngo", null)
        base.parties.link(shared.id, b.id)
        return TwoFarms(
            a = a,
            b = b,
            shared = shared,
            onlyA = base.parties.add(a.id, "Papa Ekane", null),
            onlyB = base.parties.add(b.id, "Tantine Biloa", null),
            tankA = base.tanks.add(a.id, TankDraft("Bac A", TankType.Tarp, TankShape.Known(4_000))),
            tankB = base.tanks.add(b.id, TankDraft("Bac B", TankType.Concrete, TankShape.Round(200, 100))),
        )
    }

    @Test
    fun `aucune lecture de la ferme A ne rend une ligne de la ferme B`() =
        runTest {
            val f = twoFarms()
            val a = f.a.id.value
            val b = f.b.id.value

            assertEquals(
                a,
                base.db
                    .farmDao()
                    .farm(a)!!
                    .farmId,
            )

            val parties =
                base.db
                    .partyDao()
                    .partiesOf(a)
                    .map { it.id }
                    .toSet()
            assertEquals(setOf(f.shared.id.value, f.onlyA.id.value), parties)

            assertEquals(
                a,
                base.db
                    .partyDao()
                    .link(f.shared.id.value, a)!!
                    .farmId,
            )
            assertNull(base.db.partyDao().link(f.onlyB.id.value, a))
            assertEquals(
                listOf(f.tankA.id.value),
                base.db
                    .tankDao()
                    .tanks(a)
                    .map { it.id },
            )
            assertEquals(
                a,
                base.db
                    .farmDao()
                    .observeFarm(a)
                    .first()!!
                    .farmId,
            )
            assertEquals(
                listOf(f.tankA.id.value),
                base.db
                    .tankDao()
                    .observeTanks(a)
                    .first()
                    .map { it.id },
            )
            assertEquals(
                b,
                base.db
                    .partyDao()
                    .link(f.onlyB.id.value, b)!!
                    .farmId,
            )
        }

    @Test
    fun `les dépôts ne voient que la ferme demandée`() =
        runTest {
            val f = twoFarms()
            assertEquals(listOf(f.shared, f.onlyA).sortedBy { it.name }, base.parties.partiesOf(f.a.id))
            assertEquals(listOf(f.shared, f.onlyB).sortedBy { it.name }, base.parties.partiesOf(f.b.id))
            assertEquals(f.a, base.farms.farm(f.a.id))
            assertEquals(listOf(f.tankA), base.tanks.tanks(f.a.id))
            assertEquals(listOf(f.tankB), base.tanks.tanks(f.b.id))
        }

    /** Un lot, chaque nature d'événement et un poids d'unité dans la ferme ; rend l'identifiant du lot. */
    private suspend fun husbandry(
        farm: Farm,
        tank: Tank,
    ): Batch {
        base.feeding.save(farm.id, tank.id, FeedingMode.OwnPercent, FeedingChoices(ownPct = 3.0))
        val batch = base.batches.start(farm.id, BatchDraft(tank.id, HusbandryFixture.STOCKED_ON, 300))
        val unit =
            base.units
                .add(farm.id, "bol")
                .id.value
        base.units.weigh(farm.id, UnitWeight(unit, 180, LocalDateTime(HusbandryFixture.TODAY, LocalTime(6, 0))))
        val money = Money(100, CurrencyCode.XAF)
        val fed = base.journal.record(farm.id, batch.id, HusbandryFixture.meal(FeedQuantity.Units(2, unit)))
        val others =
            listOf(
                HusbandryEntry.Appetite(fed.id, Appetite.AteFast),
                HusbandryEntry.Deaths(1),
                HusbandryEntry.Sale(1),
                HusbandryEntry.Weighing(WeighingSample.Estimated(600)),
                HusbandryEntry.Count(298),
                HusbandryEntry.StockDeclared(null),
                HusbandryEntry.OpeningCosts(1, money, money),
            )
        others.forEach { base.journal.record(farm.id, batch.id, it, source = RecordSource.Takeover) }
        return batch
    }

    /** Toutes les lectures de l'élevage, appelées avec la ferme [farmId] et le lot [batchId] : les `farmId` rendus. */
    private suspend fun husbandryReads(
        farmId: String,
        batchId: String,
    ): List<List<String>> {
        val lots = base.db.batchDao()
        val events = base.db.husbandryDao()
        return listOf(
            listOfNotNull(lots.batch(farmId, batchId)?.farmId),
            listOfNotNull(lots.totals(farmId, batchId)?.farmId),
            events.meals(farmId, batchId).map { it.farmId },
            events.appetites(farmId, batchId).map { it.farmId },
            events.deaths(farmId, batchId).map { it.farmId },
            events.sales(farmId, batchId).map { it.farmId },
            events.weighings(farmId, batchId).map { it.farmId },
            events.counts(farmId, batchId).map { it.farmId },
            events.declarations(farmId, batchId).map { it.farmId },
            events.openingCosts(farmId, batchId).map { it.farmId },
        )
    }

    @Test
    fun `l'élevage de la ferme B est invisible et intouchable depuis la ferme A`() =
        runTest {
            val f = twoFarms()
            val batchA = husbandry(f.a, f.tankA)
            val batchB = husbandry(f.b, f.tankB)
            val a = f.a.id.value

            assertEquals(List(10) { listOf(a) }, husbandryReads(a, batchA.id.value))
            assertEquals(List(10) { emptyList() }, husbandryReads(a, batchB.id.value))
            assertEquals(
                listOf(a),
                base.db
                    .batchDao()
                    .batches(a)
                    .map { it.farmId },
            )
            assertEquals(
                listOf(a),
                base.db
                    .batchDao()
                    .units(a)
                    .map { it.farmId },
            )
            assertEquals(
                listOf(a),
                base.db
                    .husbandryDao()
                    .unitWeights(a)
                    .map { it.farmId },
            )

            val tanks = base.db.tankDao()
            assertEquals(a, tanks.feeding(a, f.tankA.id.value)?.farmId)
            assertNull(tanks.feeding(a, f.tankB.id.value))
            HusbandryFixture.assertRefused(HusbandryRefusal.UnknownTank) {
                base.feeding.save(f.a.id, f.tankB.id, FeedingMode.Satiety, FeedingChoices())
            }

            HusbandryFixture.assertRefused(HusbandryRefusal.UnknownTank) {
                base.batches.start(f.a.id, BatchDraft(f.tankB.id, HusbandryFixture.STOCKED_ON))
            }
            HusbandryFixture.assertRefused(
                HusbandryRefusal.UnknownBatch,
            ) { base.journal.record(f.a.id, batchB.id, HusbandryEntry.Deaths(1)) }
            val unitB =
                base.units
                    .units(f.b.id)
                    .single()
                    .id.value
            HusbandryFixture.assertRefused(HusbandryRefusal.UnknownUnit) {
                base.journal.record(f.a.id, batchA.id, HusbandryFixture.meal(FeedQuantity.Units(2, unitB), rank = 2))
            }

            HusbandryFixture.assertRefused(HusbandryRefusal.UnknownBatch) { base.batches.close(f.a.id, batchB.id) }
            base.batches.close(f.b.id, batchB.id)
            assertEquals(emptyList(), base.db.husbandryDao().closures(a))
            HusbandryFixture.assertRefused(HusbandryRefusal.UnknownBatch) { base.batches.reopen(f.a.id, batchB.id) }
        }

    @Test
    fun `purger la ferme A efface tout son élevage et laisse celui de la ferme B`() =
        runTest {
            val f = twoFarms()
            val batchA = husbandry(f.a, f.tankA)
            val batchB = husbandry(f.b, f.tankB)
            base.batches.close(f.a.id, batchA.id)
            base.batches.close(f.b.id, batchB.id)
            val totalsB = base.batches.totals(f.b.id, batchB.id)
            base.purge.purge(f.a.id)
            // La table entière est comptée : une ligne oubliée de la ferme A se verrait.
            val tables =
                EntryKind.entries.map { it.code } + listOf("unit_weight_event", "batch", "batch_totals", "feeding_unit", "tank_feeding")
            assertEquals(tables.associateWith { 1L }, tables.associateWith { base.count(it) })
            assertEquals(List(10) { listOf(f.b.id.value) }, husbandryReads(f.b.id.value, batchB.id.value))
            assertEquals(totalsB, base.batches.totals(f.b.id, batchB.id))
        }

    @Test
    fun `purger la ferme A laisse la ferme B intacte, contact partagé compris`() =
        runTest {
            val f = twoFarms()
            val outboxB = base.db.outboxDao().forScope("farm:${f.b.id.value}")

            base.purge.purge(f.a.id)

            assertNull(base.farms.farm(f.a.id))
            assertEquals(listOf(f.b), base.farms.farms())
            assertEquals(emptyList(), base.parties.partiesOf(f.a.id))
            assertEquals(emptyList(), base.tanks.tanks(f.a.id))
            assertEquals(listOf(f.tankB), base.tanks.tanks(f.b.id))
            assertEquals(listOf(f.shared, f.onlyB).sortedBy { it.name }, base.parties.partiesOf(f.b.id))
            assertNull(base.db.partyDao().party(f.onlyA.id.value))
            assertEquals(emptyList(), base.db.outboxDao().forScope("farm:${f.a.id.value}"))
            assertEquals(outboxB, base.db.outboxDao().forScope("farm:${f.b.id.value}"))
            val accountParties =
                base.db
                    .outboxDao()
                    .forScope("account")
                    .map { it.entityId }
                    .toSet()
            assertEquals(setOf(f.shared.id.value, f.onlyB.id.value), accountParties)
        }
}
