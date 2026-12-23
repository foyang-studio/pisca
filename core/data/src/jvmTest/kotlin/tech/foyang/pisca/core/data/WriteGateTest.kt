package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.entity.FarmEntity
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.model.FarmId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.days

/** La porte d'écriture : pas d'écriture sans outbox, et l'outbox se lit dans l'ordre de l'appareil. */
class WriteGateTest {
    private val base = TestBase()

    @Test
    fun `une écriture sans ligne d'outbox est refusée et annulée`() =
        runTest {
            val id = FarmId.new().value
            val error =
                assertFailsWith<IllegalStateException> {
                    base.writer.write {
                        val stamp = stamp()
                        farmWrites.insert(
                            FarmEntity(
                                id,
                                "Ferme A",
                                "CM",
                                "Africa/Douala",
                                null,
                                null,
                                null,
                                stamp.recordedAt,
                                stamp.seq,
                                stamp.deviceId,
                                stamp.source.code,
                                null,
                                null,
                            ),
                        )
                    }
                }
            assertEquals("Écriture sans ligne d'outbox (ADR-009 §1)", error.message)
            assertEquals(0, base.count("farm"))
            assertEquals(0, base.count("local_sequence"))
        }

    @Test
    fun `l'outbox se lit dans l'ordre d'écriture, même quand l'horloge recule`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val first = base.parties.add(farm.id, "Mama Ngo", null)
            base.clock.advance((-3).days)
            val second = base.parties.add(farm.id, "Papa Ewane", null)

            val operations = base.db.outboxDao().forScope(OutboxScope.Farm(farm.id).code)
            assertEquals(listOf("farm", "party_farm", "party_farm"), operations.map { it.entityType })
            val partyOrder = operations.drop(1).map { op -> listOf(first, second).first { op.payload.contains(it.id.value) } }
            assertEquals(listOf(first, second), partyOrder)
            assertEquals(operations.map { it.seq }.sorted(), operations.map { it.seq })
            // Le cas que seq corrige : l'opId (UUIDv7) et la date reculent avec l'horloge.
            assertEquals(true, operations[2].opId < operations[1].opId)
            assertEquals(true, operations[2].occurredAt < operations[1].occurredAt)
        }

    @Test
    fun `un lien effacé puis relié revit, avec sa ligne d'outbox`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val party = base.parties.add(farm.id, "Mama Ngo", null)
            base.exec("UPDATE party_farm SET deletedAt = 1")
            assertEquals(emptyList(), base.parties.partiesOf(farm.id))

            base.parties.link(party.id, farm.id)

            assertEquals(listOf(party), base.parties.partiesOf(farm.id))
            assertEquals(1, base.count("party_farm"))
            assertEquals(
                2,
                base.db
                    .outboxDao()
                    .forScope(OutboxScope.Farm(farm.id).code)
                    .count { it.entityType == "party_farm" },
            )
        }
}
