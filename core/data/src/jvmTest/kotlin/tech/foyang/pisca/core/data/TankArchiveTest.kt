package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

/** Archivage d'un bac : il sort des listes, son histoire reste (ADR-006 §1). */
class TankArchiveTest {
    private suspend fun HusbandryFixture.second() = base.tanks.add(farm.id, TankDraft("Bac 2", TankType.Tarp, TankShape.Known(4_000)))

    private suspend fun HusbandryFixture.tankLines() =
        base.db
            .outboxDao()
            .forScope("farm:${farm.id.value}")
            .filter { it.entityType == "tank" && it.entityId == tank.id.value }
            .map { Json.parseToJsonElement(it.payload).jsonObject }

    @Test
    fun `un bac archivé sort des listes, ses lots restent consultables, et il revient`() =
        runTest {
            with(HusbandryFixture.create()) {
                val other = second()
                val batch = start()
                val closed = base.batches.close(farm.id, batch.id)

                base.archive.archive(farm.id, tank.id)
                assertEquals(listOf(other), base.tanks.tanks(farm.id))
                assertEquals(listOf(other), base.tanks.observe(farm.id).first())
                assertEquals(listOf(tank), base.archive.archived(farm.id))
                assertEquals(listOf(closed), base.batches.batches(farm.id))
                assertEquals(300, closed.fish())

                base.archive.restore(farm.id, tank.id)
                assertEquals(listOf(tank, other), base.tanks.tanks(farm.id))
                assertEquals(emptyList(), base.archive.archived(farm.id))
            }
        }

    @Test
    fun `chaque geste part dans l'outbox une seule fois et ne cite que sa date`() =
        runTest {
            with(HusbandryFixture.create()) {
                second()
                val sent = tankLines().size
                base.archive.restore(farm.id, tank.id)
                repeat(2) { base.archive.archive(farm.id, tank.id) }
                repeat(2) { base.archive.restore(farm.id, tank.id) }
                val lines = tankLines().drop(sent)
                assertEquals(
                    List(2) { listOf("archivedAt") },
                    lines.map { line -> line.getValue("changedFields").jsonArray.map { it.jsonPrimitive.content } },
                )
                assertEquals(listOf(true, false), lines.map { "archivedAt" in it })
                base.exec("CREATE TRIGGER coupure BEFORE INSERT ON outbox BEGIN SELECT RAISE(ABORT, 'coupure'); END")
                assertFails { base.archive.archive(farm.id, tank.id) }
                assertEquals(emptyList(), base.archive.archived(farm.id))
            }
        }

    @Test
    fun `l'archivage est refusé si un lot est ouvert, ou si c'est le dernier bac en service`() =
        runTest {
            with(HusbandryFixture.create()) {
                val other = second()
                val batch = start()
                assertRefused(HusbandryRefusal.TankOccupied) { base.archive.archive(farm.id, tank.id) }
                base.batches.close(farm.id, batch.id)
                base.archive.archive(farm.id, other.id)
                assertRefused(HusbandryRefusal.LastTank) { base.archive.archive(farm.id, tank.id) }
                assertRefused(HusbandryRefusal.UnknownTank) { base.archive.archive(farm.id, TankId.new()) }
                assertRefused(HusbandryRefusal.UnknownTank) { base.archive.archive(FarmId.new(), tank.id) }
                assertRefused(HusbandryRefusal.UnknownTank) { base.archive.restore(FarmId.new(), other.id) }
                assertEquals(listOf(tank), base.tanks.tanks(farm.id))
            }
        }

    @Test
    fun `un bac archivé ne reçoit ni lot, ni réouverture, ni réglage`() =
        runTest {
            with(HusbandryFixture.create()) {
                second()
                val batch = start()
                base.batches.close(farm.id, batch.id)
                base.archive.archive(farm.id, tank.id)
                assertRefused(HusbandryRefusal.TankArchived) { start() }
                assertRefused(HusbandryRefusal.TankArchived) { base.batches.reopen(farm.id, batch.id) }
                assertRefused(HusbandryRefusal.TankArchived) { base.feeding.save(farm.id, tank.id, tank.feedingMode, FeedingChoices()) }
                base.archive.restore(farm.id, tank.id)
                assertEquals(batch, base.batches.reopen(farm.id, batch.id))
            }
        }

    @Test
    fun `corriger la ferme laisse ses bacs archivés tranquilles`() =
        runTest {
            with(HusbandryFixture.create()) {
                val other = second()
                base.batches.close(farm.id, start().id)
                base.archive.archive(farm.id, tank.id)
                val shown = TankDraft("Grand bac", other.type, other.shape, other.feedingMode, other.id)
                base.correction.correct(
                    farm.id,
                    FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", false, null, listOf(shown)),
                )
                assertEquals(listOf(tank), base.archive.archived(farm.id))
                assertEquals(listOf("Grand bac"), base.tanks.tanks(farm.id).map { it.name })
            }
        }
}
