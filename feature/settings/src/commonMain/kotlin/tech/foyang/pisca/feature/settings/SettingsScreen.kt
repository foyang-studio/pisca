package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_title
import tech.foyang.pisca.feature.settings.resources.farm_title
import tech.foyang.pisca.feature.settings.resources.settings_appearance_detail
import tech.foyang.pisca.feature.settings.resources.settings_farm_detail
import tech.foyang.pisca.feature.settings.resources.settings_help
import tech.foyang.pisca.feature.settings.resources.settings_help_detail
import tech.foyang.pisca.feature.settings.resources.settings_title

/**
 * Ma ferme (E1, ADR-017) : la ferme, l'apparence, l'aide. Le premier écran de sa destination : pas de flèche de retour, la barre
 * est là. Le « ? » ouvre l'article de cet écran, la dernière rangée toute l'aide. [contentPadding] est la place que la barre cache.
 */
@Composable
public fun SettingsScreen(
    onOpen: (Route) -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.settings_title), onSearch = onSearch, onHelp = onHelp)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                .widthIn(max = PiscaLayout.proseMaxWidth),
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
}
