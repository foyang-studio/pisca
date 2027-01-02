package tech.foyang.pisca.feature.stocking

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
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.ui.form.BigButton
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.FormMessage
import tech.foyang.pisca.core.ui.form.FormNavigation
import tech.foyang.pisca.core.ui.form.LeaveDialog
import tech.foyang.pisca.core.ui.format.waterLiters
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_back
import tech.foyang.pisca.feature.stocking.resources.stocking_done
import tech.foyang.pisca.feature.stocking.resources.stocking_done_close
import tech.foyang.pisca.feature.stocking.resources.stocking_done_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_leave_text
import tech.foyang.pisca.feature.stocking.resources.stocking_missing
import tech.foyang.pisca.feature.stocking.resources.stocking_occupied
import tech.foyang.pisca.feature.stocking.resources.stocking_occupied_why
import tech.foyang.pisca.feature.stocking.resources.stocking_problems
import tech.foyang.pisca.feature.stocking.resources.stocking_retry
import tech.foyang.pisca.feature.stocking.resources.stocking_save_failed
import tech.foyang.pisca.feature.stocking.resources.stocking_save_new
import tech.foyang.pisca.feature.stocking.resources.stocking_save_under_way
import tech.foyang.pisca.feature.stocking.resources.stocking_saving
import tech.foyang.pisca.feature.stocking.resources.stocking_tank
import tech.foyang.pisca.feature.stocking.resources.stocking_title
import tech.foyang.pisca.feature.stocking.resources.stocking_unreadable

/**
 * Mettre un lot dans un bac : un nouveau (US-11), ou un lot déjà en cours, avec les totaux que l'éleveur connaît (US-10).
 * Des nombres approchés suffisent, et rien n'est écrit avant l'appui sur le bouton du bas.
 */
@Composable
public fun StockingScreen(
    viewModel: StockingViewModel,
    navigation: FormNavigation,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.unsaved, navigation) { navigation.hold(state.unsaved) }
    StockingContent(
        state = state,
        edit = viewModel::edit,
        onSubmit = viewModel::submit,
        onRetry = viewModel::retry,
        onBack = navigation::back,
        onSearch = navigation::search,
        onHelp = navigation::help,
        modifier = modifier,
    )
    if (navigation.leaving) LeaveDialog(stringResource(Res.string.stocking_leave_text), navigation)
}

@Composable
internal fun StockingContent(
    state: StockingUiState,
    edit: Edit = {},
    onSubmit: () -> Unit = {},
    onRetry: () -> Unit = {},
    onBack: () -> Unit = {},
    onSearch: () -> Unit = {},
    onHelp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Un texte très grossi a besoin de tout l'écran : l'en-tête défile alors avec le reste.
    val pinned = !PiscaTheme.enlarged
    val header = @Composable { Header(state.desk, onBack, onSearch, onHelp) }
    Column(modifier.fillMaxSize()) {
        if (pinned) header()
        // Le résultat se lit depuis son début, pas depuis le bouton du bas du formulaire.
        key(state.phase) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!pinned) header()
                Column(
                    modifier =
                        Modifier
                            .besideBar()
                            .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                            .widthIn(max = PiscaLayout.proseMaxWidth),
                    verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
                ) { Phase(state, edit, onSubmit, onRetry, onBack) }
            }
        }
    }
}

@Composable
private fun Header(
    desk: StockingDesk?,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
) {
    ScreenHeader(stringResource(Res.string.stocking_title), onBack = onBack, onSearch = onSearch, onHelp = onHelp) {
        if (desk == null) return@ScreenHeader
        Column(Modifier.padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4)) {
            Text(
                stringResource(Res.string.stocking_tank, desk.tank.name, waterLiters(desk.tank.volumeLiters)),
                style = MaterialTheme.typography.bodyLarge,
            )
            desk.species
                ?.names
                ?.get(LANGUAGE)
                ?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun Phase(
    state: StockingUiState,
    edit: Edit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    when (state.phase) {
        StockingPhase.Loading -> {
            // Une lecture prend quelques millisecondes : l'en-tête suffit, un texte clignoterait.
        }

        StockingPhase.Unreadable -> {
            FormMessage(stringResource(Res.string.stocking_unreadable), null, stringResource(Res.string.stocking_retry), onRetry)
        }

        StockingPhase.Missing -> {
            FormMessage(stringResource(Res.string.stocking_missing), null, stringResource(Res.string.stocking_back), onBack)
        }

        StockingPhase.Occupied -> {
            val why = stringResource(Res.string.stocking_occupied_why)
            FormMessage(stringResource(Res.string.stocking_occupied), why, stringResource(Res.string.stocking_back), onBack)
        }

        StockingPhase.Form -> {
            state.desk?.let { StockingQuestions(state, it, edit) }
            StockingSummary(state.entry, state.preview)
            Footer(state, onSubmit)
        }

        StockingPhase.Saved -> {
            val detail =
                stringResource(
                    Res.string.stocking_done_detail,
                    state.desk
                        ?.tank
                        ?.name
                        .orEmpty(),
                )
            FormMessage(stringResource(Res.string.stocking_done), detail, stringResource(Res.string.stocking_done_close), onBack) {
                StockingSummary(state.entry, state.preview)
            }
        }
    }
}

@Composable
private fun Footer(
    state: StockingUiState,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        if (state.saveFailed) {
            ErrorText(stringResource(Res.string.stocking_save_failed))
        } else if (state.problems.isNotEmpty()) {
            ErrorText(stringResource(Res.string.stocking_problems))
        }
        val label =
            when {
                state.saving -> Res.string.stocking_saving
                state.saveFailed -> Res.string.stocking_retry
                state.entry.underWay -> Res.string.stocking_save_under_way
                else -> Res.string.stocking_save_new
            }
        BigButton(stringResource(label), onSubmit, enabled = !state.saving)
    }
}

/** La langue de l'app : le français, seul jusqu'à l'arrivée des autres. */
private const val LANGUAGE = "fr"
