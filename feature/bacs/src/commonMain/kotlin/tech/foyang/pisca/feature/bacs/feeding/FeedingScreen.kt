package tech.foyang.pisca.feature.bacs.feeding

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.form.BigButton
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.FormMessage
import tech.foyang.pisca.core.ui.form.FormNavigation
import tech.foyang.pisca.core.ui.form.LeaveDialog
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.feeding_back
import tech.foyang.pisca.feature.bacs.resources.feeding_leave
import tech.foyang.pisca.feature.bacs.resources.feeding_missing
import tech.foyang.pisca.feature.bacs.resources.feeding_no_count
import tech.foyang.pisca.feature.bacs.resources.feeding_no_model
import tech.foyang.pisca.feature.bacs.resources.feeding_no_model_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_problems
import tech.foyang.pisca.feature.bacs.resources.feeding_proposed
import tech.foyang.pisca.feature.bacs.resources.feeding_retry
import tech.foyang.pisca.feature.bacs.resources.feeding_save
import tech.foyang.pisca.feature.bacs.resources.feeding_save_failed
import tech.foyang.pisca.feature.bacs.resources.feeding_saving
import tech.foyang.pisca.feature.bacs.resources.feeding_title
import tech.foyang.pisca.feature.bacs.resources.feeding_unreadable

/** La méthode d'un bac (US-29) : l'app propose, l'éleveur change tout ce qu'il veut, et rien ne s'écrit avant le bouton du bas. */
@Composable
public fun FeedingScreen(
    viewModel: FeedingViewModel,
    navigation: FormNavigation,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.unsaved, state.phase, navigation) {
        navigation.hold(state.unsaved)
        // La fiche du bac montre ce qui vient d'être enregistré : y revenir est la confirmation.
        if (state.phase == FeedingPhase.Saved) navigation.back()
    }
    FeedingContent(state, viewModel, modifier, navigation)
    if (navigation.leaving) LeaveDialog(stringResource(Res.string.feeding_leave), navigation)
}

@Composable
internal fun FeedingContent(
    state: FeedingUiState,
    actions: FeedingActions,
    modifier: Modifier = Modifier,
    navigation: FormNavigation? = null,
) {
    // Un texte très grossi a besoin de tout l'écran : l'en-tête défile alors avec le reste.
    val pinned = !PiscaTheme.enlarged
    val back: () -> Unit = { navigation?.back() }
    val header =
        @Composable {
            ScreenHeader(
                stringResource(Res.string.feeding_title),
                onBack = back,
                onSearch = { navigation?.search() },
                onHelp = { navigation?.help() },
            ) {
                state.desk?.let {
                    Text(
                        it.overview.tank.name,
                        Modifier.padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    Column(modifier.fillMaxSize()) {
        if (pinned) header()
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (!pinned) header()
            Column(
                modifier =
                    Modifier
                        .besideBar()
                        .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                        .widthIn(max = PiscaLayout.proseMaxWidth),
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
            ) { Phase(state, actions, back) }
        }
    }
}

@Composable
private fun Phase(
    state: FeedingUiState,
    actions: FeedingActions,
    onBack: () -> Unit,
) {
    when (state.phase) {
        FeedingPhase.Loading, FeedingPhase.Saved -> {
            // Quelques millisecondes : l'en-tête suffit, un texte clignoterait.
        }

        FeedingPhase.Unreadable -> {
            FormMessage(stringResource(Res.string.feeding_unreadable), null, stringResource(Res.string.feeding_retry), actions::retry)
        }

        FeedingPhase.Missing -> {
            FormMessage(stringResource(Res.string.feeding_missing), null, stringResource(Res.string.feeding_back), onBack)
        }

        FeedingPhase.NoModel -> {
            val why = stringResource(Res.string.feeding_no_model_detail)
            FormMessage(stringResource(Res.string.feeding_no_model), why, stringResource(Res.string.feeding_back), onBack)
        }

        FeedingPhase.Form -> {
            state.desk?.let { Form(state, it, actions) }
        }
    }
}

@Composable
private fun Form(
    state: FeedingUiState,
    desk: FeedingDesk,
    actions: FeedingActions,
) {
    if (desk.proposed && !state.unsaved) QuietText(stringResource(Res.string.feeding_proposed))
    MethodQuestion(state, actions)
    val answers = state.answers
    if (answers != null) {
        Advice(desk.advise(answers), answers, actions)
        return
    }
    if (desk.lacksCount(state.entry.mode)) QuietText(stringResource(Res.string.feeding_no_count))
    when (state.entry.mode) {
        FeedingMode.Calculated -> CalculatedQuestions(state.entry, actions)
        FeedingMode.OwnPercent -> PercentQuestion(state, actions)
        FeedingMode.OwnQuantities -> UnitQuestion(state.entry, desk.units, actions)
        FeedingMode.Satiety -> Unit
    }
    TimesQuestion(state, desk, actions)
    Footer(state, actions::submit)
}

@Composable
private fun Footer(
    state: FeedingUiState,
    onSubmit: () -> Unit,
) {
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        if (state.saveFailed) {
            ErrorText(stringResource(Res.string.feeding_save_failed))
        } else if (state.problems.isNotEmpty()) {
            ErrorText(stringResource(Res.string.feeding_problems))
        }
        val label =
            when {
                state.saving -> Res.string.feeding_saving
                state.saveFailed -> Res.string.feeding_retry
                else -> Res.string.feeding_save
            }
        BigButton(stringResource(label), onSubmit, enabled = !state.saving)
    }
}
