package tech.foyang.pisca.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.compose.koinInject
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.feature.settings.FarmGlanceViewModel
import tech.foyang.pisca.feature.settings.SettingsScreen

/** Ma ferme : la ferme en tête, et un bac touché s'ouvre dans Bacs. */
@Composable
internal fun MyFarm(
    stack: RouteStack,
    panes: TankPanes,
    crashRecorder: CrashRecorder?,
    underBar: PaddingValues,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
) {
    val readName = koinInject<ReadFarmName>()
    val readTanks = koinInject<ReadTanks>()
    SettingsScreen(
        viewModel { FarmGlanceViewModel(readName, readTanks, onFailure = { crashRecorder?.record(it) }) },
        onOpen = stack::open,
        onOpenTank = { panes.choose(stack, it) },
        onSearch = onSearch,
        onHelp = onHelp,
        contentPadding = underBar,
        across = panes.across,
    )
}
