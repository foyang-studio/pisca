package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.testing.FixedClock
import java.lang.reflect.Proxy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** La ferme en tête de Ma ferme. Sa lecture sur une vraie base est dans `StockFromTankTest`. */
@OptIn(ExperimentalCoroutinesApi::class)
class FarmGlanceViewModelTest {
    private var broken = true
    private val failures = mutableListOf<Throwable>()
    private val active =
        object : ActiveFarm {
            override val state = MutableStateFlow(ActiveFarmState.Loading)

            override suspend fun current(): FarmId? = if (broken) error("base illisible") else null

            override suspend fun select(farmId: FarmId) = Unit
        }
    private val readTanks =
        ReadTanks(active, untouched(), untouched(), ReadCurrentBatches(untouched(), untouched(), untouched(), FixedClock()))
    private val viewModel = FarmGlanceViewModel(ReadFarmName(active, untouched()), readTanks, failures::add)

    @BeforeTest
    fun main() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun reset() = Dispatchers.resetMain()

    @Test
    fun `une lecture ratee se note, ne montre rien de faux, et la suivante se montre`() =
        runTest {
            val empty = FarmGlanceState(FarmGlance(name = null, emptyList()), answered = true)
            assertFalse(viewModel.state.value.answered)
            viewModel.refresh()
            advanceUntilIdle()
            assertEquals(FarmGlanceState(farm = null, answered = true), viewModel.state.value)
            assertEquals(listOf("base illisible"), failures.map { it.message })
            broken = false
            viewModel.refresh()
            advanceUntilIdle()
            assertEquals(empty, viewModel.state.value)
            broken = true
            viewModel.refresh()
            advanceUntilIdle()
            assertEquals(empty, viewModel.state.value)
        }

    private inline fun <reified T> untouched(): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
            error("appel inattendu : ${method.name}")
        } as T
}
