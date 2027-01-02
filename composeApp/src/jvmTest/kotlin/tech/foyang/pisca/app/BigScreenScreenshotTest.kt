package tech.foyang.pisca.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.takahirom.roborazzi.captureRoboImage
import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.screen.LocalWindowFold
import tech.foyang.pisca.core.ui.screen.WindowFold
import tech.foyang.pisca.feature.bacs.TankDetailContent
import tech.foyang.pisca.feature.bacs.TankDetailUiState
import tech.foyang.pisca.feature.bacs.TanksContent
import tech.foyang.pisca.feature.bacs.TanksUiState
import tech.foyang.pisca.feature.settings.SettingsScreen
import tech.foyang.pisca.feature.today.TodayContent
import tech.foyang.pisca.feature.today.TodayUiState
import kotlin.test.Test

/** Tablette en paysage et en portrait, pliable déplié, pliable à moitié ouvert : l'écran entier, barre comprise. */
@OptIn(ExperimentalTestApi::class)
class BigScreenScreenshotTest {
    private val farm = FarmId.new()
    private val tanks =
        listOf(
            Tank(TankId.new(), farm, "Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000, FeedingMode.Satiety),
            Tank(TankId.new(), farm, "Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500, FeedingMode.Satiety),
            Tank(TankId.new(), farm, "Bac 3", TankType.Concrete, TankShape.Round(300, 100), 7_068, FeedingMode.Satiety),
        )
    private val day =
        FarmDay(
            Farm(farm, "Ferme Mbouda", "CM", "Africa/Douala"),
            LocalDateTime(2026, 12, 30, 7, 5),
            tanks.map { TankDay.Empty(it) },
            units = emptyList(),
            weights = UnitWeights(emptyList()),
        )
    private val overviews = tanks.map { TankOverview(it, current = null) }

    @Test
    fun bigScreens() {
        for ((name, size) in mapOf("foldable" to (673 to 841), "landscape" to (1280 to 800), "portrait" to (800 to 1280))) {
            for (destination in Destination.entries) {
                for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) capture(name, size, destination, mode)
            }
        }
    }

    @Test
    fun halfOpen() {
        val vertical = WindowFold(IntRect(FOLD - HALF, 0, FOLD + HALF, 900), vertical = true)
        for (destination in Destination.entries) capture("half_open", 2 * FOLD to 900, destination, ScreenPreviewMode.Light, vertical)
        val horizontal = WindowFold(IntRect(0, FOLD - HALF, 800, FOLD + HALF), vertical = false)
        capture("tabletop", 800 to 2 * FOLD, Destination.Tanks, ScreenPreviewMode.Light, horizontal)
    }

    private fun capture(
        name: String,
        size: Pair<Int, Int>,
        destination: Destination,
        mode: ScreenPreviewMode,
        fold: WindowFold? = null,
    ) = runDesktopComposeUiTest(width = size.first, height = size.second) {
        val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)), destination)
        val owner =
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        val window = WindowShape(DpSize(size.first.dp, size.second.dp), fold)
        setContent {
            ScreenPreviewFrame(mode) {
                val panes = rememberTankPanes(window).apply { noteFirst(tanks.first().id) }
                CompositionLocalProvider(LocalViewModelStoreOwner provides owner, LocalWindowFold provides fold) {
                    WithDestinationBar(stack, typing = false, window, panes.spread(stack)) { underBar ->
                        StackDisplay(stack, panes) { Screen(it, stack, panes, underBar) }
                    }
                }
            }
        }
        waitForIdle()
        val file = "${name}_${destination.name}_${mode.name}".lowercase()
        onRoot().captureRoboImage("src/jvmTest/snapshots/screens/$file.png")
    }

    @Composable
    private fun Screen(
        route: Route,
        stack: RouteStack,
        panes: TankPanes,
        underBar: PaddingValues,
    ) {
        when (route) {
            Route.Today -> {
                val state = TodayUiState(loaded = true, "Ferme Mbouda", tanks, day = day)
                TodayContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar)
            }

            Route.Tanks -> {
                val state = TanksUiState.Ready(overviews)
                TanksContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar, beside = panes.sheetOf(stack))
            }

            is Route.TankDetail -> {
                val overview = overviews.first { it.tank.id == route.tankId }
                val sheet = TankSheet(overview, FeedingChoices(), emptyList(), emptyMap())
                TankDetailContent(TankDetailUiState.Ready(sheet), onSearch = {}, onHelp = {})
            }

            else -> {
                SettingsScreen(onOpen = {}, onSearch = {}, onHelp = {}, contentPadding = underBar)
            }
        }
    }

    private companion object {
        const val FOLD = 420
        const val HALF = 10
    }
}
