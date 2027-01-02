package tech.foyang.pisca.feature.today

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.NoteAppetite
import tech.foyang.pisca.core.domain.husbandry.UndoFed
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.today.MealGestures
import tech.foyang.pisca.core.domain.today.ReadFarmDay
import tech.foyang.pisca.core.domain.today.ReadTankDay
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.testing.FixedClock
import java.lang.reflect.Proxy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** ADR-016 : un bac d'Aujourd'hui ne montre des silures que s'il a un lot en cours. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class FishOnlyWithBatchTest {
    private val farm = Farm(FarmId.new(), "Ferme A", "CM", "Africa/Douala")
    private val tank = Tank(TankId.new(), farm.id, "Bac 1", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety)

    @BeforeTest
    fun before() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun after() = Dispatchers.resetMain()

    @Test
    fun `les silures ne sont que dans le bac qui a un lot`() {
        val empty = picture(emptySet())
        val stocked = picture(setOf(tank.id))
        val fish = empty.zip(stocked).count { (water, inhabited) -> inhabited < water - DARKER }
        assertTrue(fish > FISH, "$fish points plus sombres avec un lot")
    }

    /** Le lot se met depuis Bacs : en revenant ici, le bac doit être habité ; clôturé, il ne l'est plus. */
    @Test
    fun `un lot mis ou cloture se voit en revenant`() =
        runDesktopComposeUiTest {
            val batch = Batch(BatchId.new(), farm.id, BatchDraft(tank.id, DAY, stockedCount = 240))
            var batches = emptyList<Batch>()
            val farms = answering<FarmRepository> { flowOf(farm) }
            val day =
                ReadFarmDay(
                    answering { farm },
                    answering { listOf(tank) },
                    answering { batches },
                    answering { emptyList<Any>() },
                    ReadTankDay(answering { emptyList<Any>() }, answering { FeedingChoices() }, answering { null }),
                    FixedClock(),
                )
            val journal = answering<HusbandryJournal> { emptyList<Any>() }
            val gestures = MealGestures(MarkFed(journal), NoteAppetite(journal), UndoFed(journal))
            val active =
                object : ActiveFarm {
                    override val state = MutableStateFlow(ActiveFarmState.Selected(farm.id))

                    override suspend fun current() = farm.id

                    override suspend fun select(farmId: FarmId) = Unit
                }
            val model = TodayViewModel(active, farms, answering { flowOf(listOf(tank)) }, day, gestures)
            val app = App()
            setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides app) {
                    ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayScreen(model, onSearch = {}, onHelp = {}) }
                }
            }
            val closed = batch.copy(closedOn = DAY)
            for ((now, expected) in listOf(null to emptySet(), batch to setOf(tank.id), closed to emptySet())) {
                batches = listOfNotNull(now)
                runOnIdle { app.lifecycle.currentState = Lifecycle.State.CREATED }
                runOnIdle { app.lifecycle.currentState = Lifecycle.State.RESUMED }
                waitForIdle()
                assertEquals(expected, model.state.value.stocked)
            }
        }

    /** La clarté de chaque point de la carte, du titre « Tes bacs » au nom du bac. */
    private fun picture(stocked: Set<TankId>): List<Float> {
        var points = emptyList<Float>()
        runDesktopComposeUiTest(width = 360, height = 780) {
            val state = TodayUiState(loaded = true, tanks = listOf(tank), stocked = stocked)
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(state) } }
            val top = onNodeWithText("Tes bacs").fetchSemanticsNode().boundsInRoot.bottom
            val bottom = onNodeWithText(tank.name, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top
            val map = onRoot().captureToImage().toPixelMap()
            points = (top.toInt() until bottom.toInt()).flatMap { y -> (0 until map.width).map { x -> map[x, y].luminance() } }
        }
        return points
    }

    /** Un dépôt qui répond toujours [answer]. */
    private inline fun <reified T> answering(crossinline answer: () -> Any?): T =
        Proxy.newProxyInstance(
            T::class.java.classLoader,
            arrayOf(T::class.java),
        ) { _, _, _ -> answer() } as T

    private class App : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    }

    private companion object {
        val DAY = LocalDate(2027, 1, 2)
        const val DARKER = 0.1f
        const val FISH = 100
    }
}
