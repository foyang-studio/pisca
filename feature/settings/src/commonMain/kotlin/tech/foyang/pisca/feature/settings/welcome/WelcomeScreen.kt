package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_intro
import tech.foyang.pisca.feature.settings.resources.welcome_submit
import tech.foyang.pisca.feature.settings.resources.welcome_title

/**
 * L'accueil de configuration E1 (US-01 à US-03) : le nom facultatif, le pays, l'espèce, le cycle, les
 * bacs et la boîte de mesure. Tout fonctionne sans réseau (CA-01.3). Une fois la ferme créée, la porte
 * de l'app ouvre Aujourd'hui d'elle-même : l'écran n'a pas à naviguer.
 */
@Composable
public fun WelcomeScreen(
    viewModel: WelcomeViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WelcomeContent(
        state = state,
        actions = remember(viewModel, onSearch, onHelp) { ViewModelWelcomeActions(viewModel, onSearch, onHelp) },
        modifier = modifier,
    )
}

@Composable
internal fun WelcomeContent(
    state: WelcomeUiState,
    actions: WelcomeActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.welcome_title), onSearch = actions::search, onHelp = actions::help)
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        ) {
            Text(stringResource(Res.string.welcome_intro), style = MaterialTheme.typography.bodyLarge)
            FarmForm(state, actions)
            FarmFooter(state, stringResource(Res.string.welcome_submit), enabled = state.loaded, onSubmit = actions::submit)
        }
    }
}
