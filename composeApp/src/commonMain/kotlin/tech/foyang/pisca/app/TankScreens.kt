package tech.foyang.pisca.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.compose.koinInject
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.bacs.TankDetailScreen
import tech.foyang.pisca.feature.bacs.TankDetailViewModel
import tech.foyang.pisca.feature.bacs.TanksScreen
import tech.foyang.pisca.feature.bacs.TanksUiState
import tech.foyang.pisca.feature.bacs.TanksViewModel
import tech.foyang.pisca.feature.stocking.StockingScreen
import tech.foyang.pisca.feature.stocking.StockingViewModel

/** La liste des bacs de la ferme active. */
@Composable
internal fun TankList(
    stack: RouteStack,
    panes: TankPanes,
    crashRecorder: CrashRecorder?,
    underBar: PaddingValues,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
) {
    val readTanks = koinInject<ReadTanks>()
    val viewModel = viewModel { TanksViewModel(readTanks, onFailure = { crashRecorder?.record(it) }) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state, panes) {
        val tanks = (state as? TanksUiState.Ready)?.tanks ?: return@LaunchedEffect
        panes.noteFirst(tanks.firstOrNull()?.run { tank.id })
    }
    val sheet = panes.sheetOf(stack)
    val icons = panes.listHasIcons(stack)
    // À côté d'une fiche, le « ? » parle d'elle.
    val helpOfSheet = sheet?.let { { stack.open(helpFor(Route.TankDetail(it))) } }
    TanksScreen(
        viewModel,
        onOpen = { panes.choose(stack, it) },
        onDescribeTank = { stack.open(Route.FarmSettings(SettingKey.Tanks)) },
        onSearch = onSearch.takeIf { icons },
        onHelp = (helpOfSheet ?: onHelp).takeIf { icons },
        contentPadding = underBar,
        beside = sheet,
        columns = if (panes.stacked) 2 else 1,
    )
}

/** La fiche du bac de [route]. */
@Composable
internal fun TankSheetOf(
    route: Route.TankDetail,
    stack: RouteStack,
    panes: TankPanes,
    crashRecorder: CrashRecorder?,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
) {
    val readSheet = koinInject<ReadTankSheet>()
    TankDetailScreen(
        viewModel { TankDetailViewModel(route.tankId, readSheet, onFailure = { crashRecorder?.record(it) }) },
        onBack = stack::back.takeIf { !panes.together(stack) },
        onStock = { stack.open(Route.Stocking(route.tankId)) },
        onSearch = onSearch.takeIf { !panes.stacked },
        onHelp = onHelp.takeIf { !panes.stacked },
        low = panes.stacked,
    )
}

/** La mise d'un lot dans le bac de [route]. */
@Composable
internal fun StockingOf(
    route: Route.Stocking,
    stack: RouteStack,
    crashRecorder: CrashRecorder?,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
) {
    val open = koinInject<OpenStocking>()
    val stock = koinInject<StockTank>()
    val viewModel = viewModel { StockingViewModel(route.tankId, open, stock, onFailure = { crashRecorder?.record(it) }) }
    StockingScreen(viewModel, remember(stack, route) { StackStockingNavigation(stack, route, onSearch, onHelp) })
}
