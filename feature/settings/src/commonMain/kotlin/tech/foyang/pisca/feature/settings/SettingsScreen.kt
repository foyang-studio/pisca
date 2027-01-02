package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.screen.AcrossFold
import tech.foyang.pisca.core.ui.screen.HeaderActions
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenBody
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.ScreenTitle
import tech.foyang.pisca.core.ui.screen.WindowFold
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_title
import tech.foyang.pisca.feature.settings.resources.farm_title
import tech.foyang.pisca.feature.settings.resources.settings_appearance_detail
import tech.foyang.pisca.feature.settings.resources.settings_farm_detail
import tech.foyang.pisca.feature.settings.resources.settings_help
import tech.foyang.pisca.feature.settings.resources.settings_help_detail
import tech.foyang.pisca.feature.settings.resources.settings_title

/** Ma ferme, avec la ferme elle-même en tête, relue à chaque retour sur l'écran et dans l'app. */
@Composable
public fun SettingsScreen(
    viewModel: FarmGlanceViewModel,
    onOpen: (Route) -> Unit,
    onOpenTank: (TankId) -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    across: WindowFold? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }
    SettingsContent(state, onOpen, onOpenTank, onSearch, onHelp, modifier, contentPadding, across)
}

/**
 * Ma ferme (E1, ADR-017) : la ferme, puis ses rubriques, l'apparence et l'aide. Le premier écran de sa destination : pas de
 * flèche de retour, la barre est là. Le « ? » ouvre l'article de cet écran, la dernière rangée toute l'aide.
 *
 * @param contentPadding la place que la barre cache.
 * @param across la pliure d'un appareil à moitié ouvert : la ferme d'un côté, les rubriques de l'autre.
 */
@Composable
public fun SettingsContent(
    state: FarmGlanceState,
    onOpen: (Route) -> Unit,
    onOpenTank: (TankId) -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    across: WindowFold? = null,
) {
    val clock = rememberWaterClock()
    val rows = @Composable { if (state.answered) Rows(onOpen) }
    if (across == null) {
        ScreenBody(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding,
            header = {
                ScreenHeader(stringResource(Res.string.settings_title), onSearch = onSearch, onHelp = onHelp, clock = clock) {
                    state.farm?.let { FarmHead(it, clock, onOpenTank) }
                }
            },
        ) { rows() }
        return
    }
    // Les icônes restent en haut à droite de l'écran : au-dessus des rubriques, ou sur la ferme si l'appareil est posé à plat.
    val beside = across.vertical
    AcrossFold(
        across,
        modifier,
        before = {
            FarmPane(clock, onSearch.takeIf { !beside }, onHelp.takeIf { !beside }, contentPadding) {
                state.farm?.let { FarmHead(it, clock, onOpenTank, wrapped = true) }
            }
        },
        after = {
            val icons = @Composable { if (beside) ScreenHeader(null, onSearch = onSearch, onHelp = onHelp, clock = clock) }
            ScreenBody(Modifier.fillMaxSize(), contentPadding, header = icons) { rows() }
        },
    )
}

/** La ferme, sur tout un côté de la pliure. */
@Composable
private fun FarmPane(
    clock: WaterClock,
    onSearch: (() -> Unit)?,
    onHelp: (() -> Unit)?,
    contentPadding: PaddingValues,
    farm: @Composable () -> Unit,
) {
    WaterScene(clock, Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .besideBar(),
        ) {
            HeaderActions(onSearch, onHelp, Modifier.align(Alignment.End))
            ScreenTitle(stringResource(Res.string.settings_title))
            farm()
        }
    }
}

@Composable
private fun Rows(onOpen: (Route) -> Unit) {
    RowGroup {
        ListRow(
            title = stringResource(Res.string.farm_title),
            detail = stringResource(Res.string.settings_farm_detail),
            onClick = { onOpen(Route.FarmSettings()) },
            icon = PiscaIcons.Farm,
        )
        ListRow(
            title = stringResource(Res.string.appearance_title),
            detail = stringResource(Res.string.settings_appearance_detail),
            onClick = { onOpen(Route.Appearance()) },
            icon = PiscaIcons.Contrast,
        )
        ListRow(
            title = stringResource(Res.string.settings_help),
            detail = stringResource(Res.string.settings_help_detail),
            onClick = { onOpen(Route.Help) },
            icon = PiscaIcons.Help,
        )
    }
}
