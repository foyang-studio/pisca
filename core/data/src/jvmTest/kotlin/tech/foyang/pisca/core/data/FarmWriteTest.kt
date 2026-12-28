package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.model.RecordSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/** Chaque écriture relue par le chemin de lecture réel, outbox comprise. */
class FarmWriteTest {
    private val base = TestBase()

    @Test
    fun `une ferme créée se relit, avec sa ligne d'outbox dans la portée de la ferme`() =
        runTest {
            val farm = base.farms.create("Ferme de Bonabéri", "CM", "Africa/Douala")

            assertEquals(farm, base.farms.farm(farm.id))
            val entity = base.db.farmDao().farm(farm.id.value)!!
            assertEquals(base.clock.now().toEpochMilliseconds(), entity.recordedAt)
            assertEquals(RecordSource.Entry.code, entity.source)

            val operation =
                base.db
                    .outboxDao()
                    .forScope(OutboxScope.Farm(farm.id).code)
                    .single()
            assertEquals("farm", operation.entityType)
            assertEquals(farm.id.value, operation.entityId)
            assertEquals("upsert-entity", operation.kind)
            val payload = Json.parseToJsonElement(operation.payload).jsonObject
            assertEquals(2, payload.getValue("v").jsonPrimitive.int)
            assertEquals("Ferme de Bonabéri", payload.getValue("name").jsonPrimitive.content)
        }

    @Test
    fun `un contact part dans l'outbox du compte, son lien dans celle de la ferme`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val party = base.parties.add(farm.id, "Mama Ngo", "+237 6 99 00 00 00")

            assertEquals(listOf(party), base.parties.partiesOf(farm.id))
            val account =
                base.db
                    .outboxDao()
                    .forScope(OutboxScope.Account.code)
                    .single()
            assertEquals("party", account.entityType)
            assertEquals(party.id.value, account.entityId)
            val links =
                base.db
                    .outboxDao()
                    .forScope(OutboxScope.Farm(farm.id).code)
                    .filter { it.entityType == "party_farm" }
            assertEquals(1, links.size)
        }

    @Test
    fun `seq croît à chaque écriture et ne recule pas quand l'horloge recule`() =
        runTest {
            val first = base.farms.create("Ferme A", "CM", "Africa/Douala")
            base.clock.advance((-3).days)
            val second = base.farms.create("Ferme B", "CM", "Africa/Douala")
            base.clock.advance(5.minutes)
            val party = base.parties.add(second.id, "Papa Ekane", null)

            val seqs =
                listOf(
                    base.db
                        .farmDao()
                        .farm(first.id.value)!!
                        .seq,
                    base.db
                        .farmDao()
                        .farm(second.id.value)!!
                        .seq,
                    base.db
                        .partyDao()
                        .party(party.id.value)!!
                        .seq,
                )
            assertEquals(seqs.sorted(), seqs)
            assertEquals(seqs.distinct(), seqs)
            assertEquals(listOf(first, second), base.farms.farms())
        }

    @Test
    fun `l'appareil garde le même deviceId d'une écriture à l'autre`() =
        runTest {
            val a = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val b = base.farms.create("Ferme B", "CM", "Africa/Douala")
            val devices =
                listOf(a, b)
                    .map {
                        base.db
                            .farmDao()
                            .farm(it.id.value)!!
                            .deviceId
                    }.toSet()
            assertEquals(1, devices.size)
            assertEquals(
                base.db
                    .deviceDao()
                    .installation()!!
                    .deviceId,
                devices.single(),
            )
        }

    @Test
    fun `lier deux fois le même contact à une ferme ne crée qu'un lien`() =
        runTest {
            val a = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val b = base.farms.create("Ferme B", "CM", "Africa/Douala")
            val party = base.parties.add(a.id, "Mama Ngo", null)
            base.parties.link(party.id, b.id)
            base.parties.link(party.id, b.id)
            assertEquals(listOf(party), base.parties.partiesOf(b.id))
            assertTrue(base.db.partyDao().link(party.id.value, b.id.value) != null)
        }
}
