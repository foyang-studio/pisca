package tech.foyang.pisca.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.domain.tank.TankSheet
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
import tech.foyang.pisca.feature.settings.FarmGlance
import tech.foyang.pisca.feature.settings.FarmGlanceState
import tech.foyang.pisca.feature.settings.SettingsContent
import tech.foyang.pisca.feature.today.TodayContent
import tech.foyang.pisca.feature.today.TodayUiState

/** Les vrais écrans sur une grande fenêtre, barre comprise, avec trois bacs sans lot. */
internal class BigScreen(
    width: Int,
    height: Int,
    destination: Destination,
    private val fold: WindowFold? = null,
    empty: Boolean = false,
) {
    private val farm = FarmId.new()
    private val tanks =
        listOf(
            Tank(TankId.new(), farm, "Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000, FeedingMode.Satiety),
            Tank(TankId.new(), farm, "Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500, FeedingMode.Satiety),
            Tank(TankId.new(), farm, "Bac 3", TankType.Concrete, TankShape.Round(300, 100), 7_068, FeedingMode.Satiety),
        ).filterNot { empty }
    private val overviews = tanks.map { TankOverview(it, current = null) }
    private val window = WindowShape(DpSize(width.dp, height.dp), fold)
    private val owner =
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }

    val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)), destination)

    var panes: TankPanes? = null
        private set

    /** La fiche du premier bac, ouverte par un appui. */
    fun openSheet() = stack.open(Route.TankDetail(tanks.first().id))

    @Composable
    fun Show(mode: ScreenPreviewMode) {
        ScreenPreviewFrame(mode) {
            val panes = rememberTankPanes(window).apply { noteFirst(tanks.firstOrNull()?.id) }
            SideEffect { this.panes = panes }
            CompositionLocalProvider(LocalViewModelStoreOwner provides owner, LocalWindowFold provides fold) {
                WithDestinationBar(stack, typing = false, window, panes.spread(stack)) { underBar ->
                    StackDisplay(stack, panes) { Screen(it, panes, underBar) }
                }
            }
        }
    }

    @Composable
    private fun Screen(
        route: Route,
        panes: TankPanes,
        underBar: PaddingValues,
    ) {
        val act = {}
        when (route) {
            Route.Today -> {
                TodayContent(TodayUiState(loaded = true, "Ferme Mbouda", tanks), onSearch = {}, onHelp = {}, contentPadding = underBar)
            }

            Route.Tanks -> {
                val icons = act.takeIf { panes.listHasIcons(stack) }
                TanksContent(
                    TanksUiState.Ready(overviews),
                    onSearch = icons,
                    onHelp = icons,
                    contentPadding = underBar,
                    beside = panes.sheetOf(stack),
                    columns = if (panes.stacked) 2 else 1,
                )
            }

            is Route.TankDetail -> {
                val overview = overviews.first { it.tank.id == route.tankId }
                val sheet = TankSheet(overview, FeedingChoices(), emptyList(), emptyMap())
                val icons = act.takeIf { !panes.stacked }
                val back = act.takeIf { !panes.together(stack) }
                TankDetailContent(TankDetailUiState.Ready(sheet), onBack = back, onSearch = icons, onHelp = icons, low = panes.stacked)
            }

            else -> {
                val glance = FarmGlanceState(FarmGlance("Ferme Mbouda", overviews), answered = true)
                SettingsContent(glance, {}, {}, onSearch = {}, onHelp = {}, contentPadding = underBar, across = panes.across)
            }
        }
    }

    companion object {
        /** Un appareil à moitié ouvert, plié en son milieu : 420 px de chaque côté, moins la charnière. */
        const val FOLD = 420
        const val HALF = 10
        val upright = WindowFold(IntRect(FOLD - HALF, 0, FOLD + HALF, 900), vertical = true)
        val flat = WindowFold(IntRect(0, FOLD - HALF, 800, FOLD + HALF), vertical = false)
    }
}
