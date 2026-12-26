package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.Party
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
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
