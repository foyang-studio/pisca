package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenBody
import tech.foyang.pisca.core.ui.screen.ScreenHeader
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
) {
    val farm by viewModel.farm.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }
    SettingsContent(farm, onOpen, onOpenTank, onSearch, onHelp, modifier, contentPadding)
}

/**
 * Ma ferme (E1, ADR-017) : la ferme, puis ses rubriques, l'apparence et l'aide. Le premier écran de sa destination : pas de
 * flèche de retour, la barre est là. Le « ? » ouvre l'article de cet écran, la dernière rangée toute l'aide.
 *
 * @param farm `null` tant qu'elle n'est pas lue : rien ne s'affiche à sa place.
 * @param contentPadding la place que la barre cache.
 */
@Composable
public fun SettingsContent(
    farm: FarmGlance?,
    onOpen: (Route) -> Unit,
    onOpenTank: (TankId) -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val clock = rememberWaterClock()
    ScreenBody(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        header = {
            ScreenHeader(stringResource(Res.string.settings_title), onSearch = onSearch, onHelp = onHelp, clock = clock) {
                if (farm != null) FarmHead(farm, clock, onOpenTank)
            }
        },
    ) {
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
}
