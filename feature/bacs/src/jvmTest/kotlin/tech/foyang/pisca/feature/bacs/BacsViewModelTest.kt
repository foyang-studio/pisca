package tech.foyang.pisca.feature.bacs

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.testing.FixedClock
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Ce que les lectures rendent vraiment se vérifie sur une vraie base, dans `core:data` ; ici, quand et comment l'écran relit. */
@OptIn(ExperimentalCoroutinesApi::class)
class BacsViewModelTest {
    private val main = StandardTestDispatcher()
    private val failures = mutableListOf<Throwable>()

    /** La ferme active, première lecture de tout écran : sans ferme, il n'y a aucun bac. */
    private var activeFarm: suspend () -> FarmId? = { null }
    private val readTanks =
        ReadTanks(
            object : ActiveFarm {
                override val state = MutableStateFlow(ActiveFarmState.Loading)

                override suspend fun current() = activeFarm()

                override suspend fun select(farmId: FarmId) = Unit
            },
            untouched(),
            untouched(),
            ReadCurrentBatches(untouched(), untouched(), untouched(), FixedClock()),
        )

    @BeforeTest
    fun before() = Dispatchers.setMain(main)

    @AfterTest
    fun after() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest(main) { block() }

    @Test
    fun `la liste dit la panne, la note, et se relit`() =
        test {
            val model = TanksViewModel(readTanks, failures::add)
            assertEquals(TanksUiState.Loading, model.state.value)
            val broken = IllegalStateException("base fermée")
            activeFarm = { throw broken }
            model.refresh()
            advanceUntilIdle()
            assertEquals(TanksUiState.Unreadable, model.state.value)
            assertEquals(listOf<Throwable>(broken), failures)

            activeFarm = { null }
            model.refresh()
            advanceUntilIdle()
            assertEquals(TanksUiState.Ready(emptyList()), model.state.value)
        }

    @Test
    fun `une lecture plus ancienne ne passe pas apres une plus recente`() =
        test {
            val model = TanksViewModel(readTanks, failures::add)
            val slow = CompletableDeferred<FarmId?>()
            activeFarm = { slow.await().also { error("lecture dépassée") } }
            model.refresh()
            advanceUntilIdle()
            activeFarm = { null }
            model.refresh()
            advanceUntilIdle()
            slow.complete(null)
            advanceUntilIdle()
            assertEquals(TanksUiState.Ready(emptyList()), model.state.value)
            assertEquals(emptyList(), failures)
        }

    @Test
    fun `la fiche d'un bac disparu le dit, et une panne aussi`() =
        test {
            val model = TankDetailViewModel(TankId.new(), ReadTankSheet(readTanks, untouched(), untouched(), untouched()), failures::add)
            model.refresh()
            advanceUntilIdle()
            assertEquals(TankDetailUiState.Missing, model.state.value)
            activeFarm = { error("base fermée") }
            model.refresh()
            advanceUntilIdle()
            assertEquals(TankDetailUiState.Unreadable, model.state.value)
            assertEquals(1, failures.size)
        }
}
