package tech.foyang.pisca.feature.settings.farm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.farm_leave_quit
import tech.foyang.pisca.feature.settings.resources.farm_leave_stay
import tech.foyang.pisca.feature.settings.resources.farm_leave_text
import tech.foyang.pisca.feature.settings.resources.farm_leave_title
import tech.foyang.pisca.feature.settings.resources.farm_missing
import tech.foyang.pisca.feature.settings.resources.farm_save
import tech.foyang.pisca.feature.settings.resources.farm_title
import tech.foyang.pisca.feature.settings.welcome.FarmFooter
import tech.foyang.pisca.feature.settings.welcome.FarmForm
import tech.foyang.pisca.feature.settings.welcome.ViewModelWelcomeActions
import tech.foyang.pisca.feature.settings.welcome.WelcomeActions
import tech.foyang.pisca.feature.settings.welcome.WelcomeUiState

/**
 * La rubrique Ferme des paramètres : tout ce que l'accueil a demandé se corrige ici (CA-01.1, ENF-8.4).
 * Rien n'est écrit avant « Enregistrer » ; quitter avec une correction en attente se confirme.
 */
@Composable
public fun FarmSettingsScreen(
    viewModel: FarmSettingsViewModel,
    highlight: SettingKey?,
    navigation: FarmSettingsNavigation,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var leaving by rememberSaveable { mutableStateOf(false) }
    DisposableEffect(state.changed, navigation) {
        if (state.changed) navigation.holdBack { leaving = true }
        onDispose { navigation.holdBack(null) }
    }
    FarmSettingsContent(
        state = state,
        actions = remember(viewModel, navigation) { ViewModelWelcomeActions(viewModel, navigation::search, navigation::help) },
        highlight = highlight,
        onBack = navigation::back,
        modifier = modifier,
    )
    if (leaving) {
        LeaveDialog(
            onStay = { leaving = false },
            onQuit = {
                leaving = false
                navigation.holdBack(null)
                navigation.back()
            },
        )
    }
}

@Composable
internal fun FarmSettingsContent(
    state: WelcomeUiState,
    actions: WelcomeActions,
    highlight: SettingKey?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.farm_title), onBack = onBack, onSearch = actions::search, onHelp = actions::help)
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        ) {
            if (state.missing) {
                Text(stringResource(Res.string.farm_missing), style = MaterialTheme.typography.bodyLarge)
            } else if (state.initial != null) {
                FarmForm(state, actions, highlight)
                FarmFooter(state, stringResource(Res.string.farm_save), enabled = state.changed, onSubmit = actions::submit)
            }
        }
    }
}

@Composable
private fun LeaveDialog(
    onStay: () -> Unit,
    onQuit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStay,
        title = { Text(stringResource(Res.string.farm_leave_title)) },
        text = { Text(stringResource(Res.string.farm_leave_text)) },
        confirmButton = { TextButton(onStay) { Text(stringResource(Res.string.farm_leave_stay)) } },
        dismissButton = { TextButton(onQuit) { Text(stringResource(Res.string.farm_leave_quit)) } },
    )
}
