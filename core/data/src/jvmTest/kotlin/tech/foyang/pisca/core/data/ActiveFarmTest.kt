package tech.foyang.pisca.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.farm.RoomActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.model.FarmId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** La ferme active sur une vraie base : choix, relance, ferme purgée. */
class ActiveFarmTest {
    private val base = TestBase()

    /** Ouvre la ferme active comme l'app le fait, dans une portée qu'on annule pour simuler l'arrêt. */
    private fun TestScope.open(): Pair<RoomActiveFarm, Job> {
        val job = Job()
        val scope = CoroutineScope(coroutineContext + job)
        return RoomActiveFarm(base.db, base.writer, scope) to job
    }

    @Test
    fun `pas encore lue, puis aucune ferme avant le premier choix`() =
        runTest {
            val (active, job) = open()
            assertEquals(ActiveFarmState.Loading, active.state.value)
            assertNull(active.current())
            assertEquals(ActiveFarmState.None, active.state.first { it != ActiveFarmState.Loading })
            job.cancelAndJoin()
        }

    @Test
    fun `la ferme choisie est publiée et survit à une relance`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val (active, job) = open()
            active.select(farm.id)
            assertEquals(ActiveFarmState.Selected(farm.id), active.state.first { it is ActiveFarmState.Selected })
            job.cancelAndJoin()

            val (relaunched, again) = open()
            assertEquals(farm.id, relaunched.current())
            assertEquals(ActiveFarmState.Selected(farm.id), relaunched.state.first { it != ActiveFarmState.Loading })
            again.cancelAndJoin()
        }

    @Test
    fun `une ferme inconnue est refusée, jamais choisie implicitement`() =
        runTest {
            val (active, job) = open()
            assertFailsWith<IllegalArgumentException> { active.select(FarmId.new()) }
            assertNull(active.current())
            job.cancelAndJoin()
        }

    @Test
    fun `une ferme purgée ne reste pas active`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val (active, job) = open()
            active.select(farm.id)
            assertEquals(ActiveFarmState.Selected(farm.id), active.state.first { it is ActiveFarmState.Selected })
            base.purge.purge(farm.id)
            assertNull(active.current())
            // L'état publié, celui que lisent la porte et les écrans, suit la purge sans relance.
            assertEquals(ActiveFarmState.None, active.state.first { it != ActiveFarmState.Selected(farm.id) })
            // La purge efface aussi le choix enregistré : rien ne désigne plus une ferme disparue.
            assertNull(
                base.db
                    .activeFarmDao()
                    .activeFarmId()
                    .first(),
            )
            job.cancelAndJoin()
        }
}
