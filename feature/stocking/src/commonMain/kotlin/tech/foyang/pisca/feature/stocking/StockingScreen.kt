package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.ui.format.waterLiters
import tech.foyang.pisca.core.ui.screen.HeaderStrip
import tech.foyang.pisca.core.ui.screen.LocalWindowFold
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.screen.clearOfFold
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_back
import tech.foyang.pisca.feature.stocking.resources.stocking_done
import tech.foyang.pisca.feature.stocking.resources.stocking_done_close
import tech.foyang.pisca.feature.stocking.resources.stocking_done_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_leave_quit
import tech.foyang.pisca.feature.stocking.resources.stocking_leave_stay
import tech.foyang.pisca.feature.stocking.resources.stocking_leave_text
import tech.foyang.pisca.feature.stocking.resources.stocking_leave_title
import tech.foyang.pisca.feature.stocking.resources.stocking_missing
import tech.foyang.pisca.feature.stocking.resources.stocking_occupied
import tech.foyang.pisca.feature.stocking.resources.stocking_occupied_why
import tech.foyang.pisca.feature.stocking.resources.stocking_retry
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
    navigation: StockingNavigation,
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
    if (navigation.leaving) LeaveDialog(onStay = navigation::stay, onQuit = navigation::quit)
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
    val spots = remember { Spots() }
    var tries by remember { mutableIntStateOf(0) }
    ShowProblem(tries, state, spots)
    BoxWithConstraints(modifier.fillMaxSize()) {
        // Un texte très grossi, ou un clavier ouvert, a besoin de tout l'écran : l'en-tête se réduit à une ligne, et le bac défile.
        val pinned = !PiscaTheme.enlarged && maxHeight >= PiscaLayout.sideBarBelowHeight
        val anchored = state.phase == StockingPhase.Form && maxHeight >= PiscaLayout.sideBarBelowHeight / 2
        val title = stringResource(Res.string.stocking_title)
        val clock = rememberWaterClock()
        val footer = @Composable {
            StockingFooter(state) {
                onSubmit()
                tries++
            }
        }
        Column(Modifier.fillMaxSize()) {
            if (pinned) {
                ScreenHeader(title, onBack = onBack, onSearch = onSearch, onHelp = onHelp, clock = clock) { TankInWater(state, clock) }
            } else {
                HeaderStrip(title, onBack, onSearch, onHelp)
            }
            // Le résultat se lit depuis son début, pas depuis le bas du formulaire.
            key(state.phase) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    if (!pinned) WaterScene(clock, Modifier.fillMaxWidth()) { TankInWater(state, clock, Modifier.besideBar()) }
                    Column(
                        modifier =
                            Modifier
                                .besideBar()
                                .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                                .widthIn(max = PiscaLayout.proseMaxWidth),
                        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
                    ) { Phase(state, edit, spots, onRetry, onBack) }
                    if (state.phase == StockingPhase.Form && !anchored) footer()
                }
            }
            if (anchored) footer()
        }
    }
}

/** Après un appui refusé, la première réponse à corriger vient sous les yeux. */
@Composable
private fun ShowProblem(
    tries: Int,
    state: StockingUiState,
    spots: Spots,
) {
    val current by rememberUpdatedState(state)
    LaunchedEffect(tries) {
        if (tries == 0) return@LaunchedEffect
        // Une partie repliée s'ouvre d'abord sur ce qu'il faut y corriger.
        withFrameNanos { }
        current.problems.minOfOrNull { it.spot(current.entry) }?.let { spots.show(it) }
    }
}

/** Le bac est dessiné dans l'en-tête, et ses silures arrivent avec la réponse. */
@Composable
private fun TankInWater(
    state: StockingUiState,
    clock: WaterClock,
    modifier: Modifier = Modifier,
) {
    val desk = state.desk ?: return
    Row(
        modifier.padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4),
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(Res.string.stocking_tank, desk.tank.name, waterLiters(desk.tank.volumeLiters)),
                style = MaterialTheme.typography.bodyLarge,
            )
            desk.species
                ?.names
                ?.get(LANGUAGE)
                ?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        if (!PiscaTheme.enlarged) {
            TankPicture(desk.tank.shape, desk.tank.type, state.inhabited, Modifier.width(PICTURE), onWater = true, clock = clock)
        }
    }
}

@Composable
private fun Phase(
    state: StockingUiState,
    edit: Edit,
    spots: Spots,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    when (state.phase) {
        StockingPhase.Loading -> {
            // Une lecture prend quelques millisecondes : l'en-tête suffit, un texte clignoterait.
        }

        StockingPhase.Unreadable -> {
            Message(stringResource(Res.string.stocking_unreadable), null, stringResource(Res.string.stocking_retry), onRetry)
        }

        StockingPhase.Missing -> {
            Message(stringResource(Res.string.stocking_missing), null, stringResource(Res.string.stocking_back), onBack)
        }

        StockingPhase.Occupied -> {
            val why = stringResource(Res.string.stocking_occupied_why)
            Message(stringResource(Res.string.stocking_occupied), why, stringResource(Res.string.stocking_back), onBack)
        }

        StockingPhase.Form -> {
            state.desk?.let { StockingQuestions(state, it, edit, spots) }
            Box(spots.mark(Spot.Summary)) { StockingSummary(state.entry, state.preview) }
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
            Message(stringResource(Res.string.stocking_done), detail, stringResource(Res.string.stocking_done_close), onBack) {
                StockingSummary(state.entry, state.preview)
            }
        }
    }
}

@Composable
private fun Message(
    title: String,
    detail: String?,
    action: String,
    onAction: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (detail != null) QuietText(detail)
    }
    content()
    BigButton(action, onAction)
}

@Composable
internal fun BigButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical), enabled = enabled) { Text(label) }
}

@Composable
private fun LeaveDialog(
    onStay: () -> Unit,
    onQuit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStay,
        modifier = Modifier.clearOfFold(),
        title = { Text(stringResource(Res.string.stocking_leave_title)) },
        text = { Text(stringResource(Res.string.stocking_leave_text)) },
        confirmButton = { TextButton(onStay) { Text(stringResource(Res.string.stocking_leave_stay)) } },
        dismissButton = { TextButton(onQuit) { Text(stringResource(Res.string.stocking_leave_quit)) } },
        // La largeur d'Android centrerait la question, sous la pliure d'un appareil à moitié ouvert.
        properties = DialogProperties(usePlatformDefaultWidth = LocalWindowFold.current == null),
    )
}

/** La langue de l'app : le français, seul jusqu'à l'arrivée des autres. */
private const val LANGUAGE = "fr"

/** La largeur du bac dessiné : il laisse la place de son nom et de son volume. */
private val PICTURE = PiscaSpacing.space16 * 2
