package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_next
import tech.foyang.pisca.feature.settings.resources.welcome_submit
import tech.foyang.pisca.feature.settings.resources.welcome_tank_default_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_done

/**
 * L'accueil de configuration E1 (US-01 à US-03), une question par écran (ADR-016 §5) : la ferme, le cycle, un bac qui prend
 * forme pendant la saisie, puis la fin. Tout fonctionne sans réseau (CA-01.3). Une fois la ferme créée, la porte
 * de l'app ouvre Aujourd'hui d'elle-même : l'écran n'a pas à naviguer. [onRead] est appelé quand on sait où il s'était
 * arrêté : avant, l'écran est vide.
 */
@Composable
public fun WelcomeScreen(
    viewModel: WelcomeViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    onRead: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.loaded) { if (state.loaded) onRead() }
    // Le temps de lire où l'accueil s'était arrêté : pas de première question qui passe en un éclair.
    if (!state.loaded) return
    WelcomeContent(
        state = state,
        actions = remember(viewModel, onSearch, onHelp) { ViewModelWelcomeActions(viewModel, onSearch, onHelp) },
        moves = remember(viewModel) { ViewModelWelcomeMoves(viewModel) },
        modifier = modifier,
    )
}

/** Le bouton de l'étape. Le cycle n'en a pas : y répondre fait avancer. */
@Composable
private fun StepFooter(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
) {
    val tankName = stringResource(Res.string.welcome_tank_default_name, 1)
    val here = state.copy(problems = state.problemsHere())
    when (state.step) {
        WelcomeStep.Cycle -> Unit
        WelcomeStep.Ready -> FarmFooter(here, stringResource(Res.string.welcome_submit), state.loaded, actions::submit)
        WelcomeStep.Tank -> FarmFooter(here, stringResource(Res.string.welcome_tank_done), true) { moves.next(tankName) }
        else -> FarmFooter(here, stringResource(Res.string.welcome_next), state.loaded) { moves.next(tankName) }
    }
}

@Composable
internal fun WelcomeContent(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
    modifier: Modifier = Modifier,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.step != WelcomeStep.Farm,
        onBackCompleted = moves::back,
    )
    val title = state.title()
    // Un seul temps pour l'en-tête et tous les bacs : une seule animation à l'écran.
    val clock = rememberWaterClock()
    BoxWithConstraints(modifier.fillMaxSize().semantics { paneTitle = title }) {
        val sizes = PiscaComponentTokens.Welcome
        // Petit téléphone, puis clavier ouvert : l'eau se resserre et reste en vue, le bac continue de prendre forme.
        val room =
            when {
                PiscaTheme.enlarged || maxHeight >= sizes.compactBelow -> HeaderRoom.Full
                maxHeight >= sizes.keyboardBelow -> HeaderRoom.Compact
                else -> HeaderRoom.Keyboard
            }
        // Un texte très grossi ou un téléphone couché demandent tout l'écran : la question et le bouton défilent alors aussi.
        // La flèche, elle, reste.
        val pinned = !PiscaTheme.enlarged && maxHeight >= sizes.pinnedFrom
        Column {
            if (pinned) WelcomeHeader(state, title, actions, moves, room, clock) else WelcomeStrip(state, actions, moves)
            key(state.step, state.tankIndex) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    if (!pinned) WelcomeWater(state, title, room, clock)
                    Column(
                        modifier =
                            Modifier
                                .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                                .widthIn(max = PiscaLayout.proseMaxWidth),
                        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
                    ) {
                        StepContent(state, actions, moves, clock)
                        if (!pinned) StepFooter(state, actions, moves)
                    }
                }
            }
            if (pinned && state.step != WelcomeStep.Cycle) {
                Column(Modifier.padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)) {
                    StepFooter(state, actions, moves)
                }
            }
        }
    }
}

@Composable
private fun StepContent(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
    clock: WaterClock,
) {
    when (state.step) {
        WelcomeStep.Farm -> FarmStep(state, actions)
        WelcomeStep.Country -> CountryChoices(state, actions)
        WelcomeStep.Species -> SpeciesChoices(state, actions)
        WelcomeStep.Cycle -> CycleStep(actions, moves)
        WelcomeStep.Tank -> TankStep(state, actions, moves)
        WelcomeStep.Ready -> ReadyStep(state, actions, moves, clock)
    }
}
