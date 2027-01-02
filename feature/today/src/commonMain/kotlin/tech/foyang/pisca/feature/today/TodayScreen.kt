package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.PiscaWaits
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.format.batchInBrief
import tech.foyang.pisca.core.ui.format.stockInBrief
import tech.foyang.pisca.core.ui.format.waterLiters
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_no_batch
import tech.foyang.pisca.feature.today.resources.today_no_tank
import tech.foyang.pisca.feature.today.resources.today_retry
import tech.foyang.pisca.feature.today.resources.today_summary
import tech.foyang.pisca.feature.today.resources.today_tank_count
import tech.foyang.pisca.feature.today.resources.today_tanks
import tech.foyang.pisca.feature.today.resources.today_title
import tech.foyang.pisca.feature.today.resources.today_unreadable

/**
 * [onRead] est appelé quand la ferme et ses bacs sont lus : avant, l'écran n'a que son titre. [contentPadding] est la place que
 * la barre cache : le bout du défilement s'arrête au-dessus d'elle.
 *
 * Aujourd'hui : les repas du jour de chaque bac, puis les bacs. [onStock] met un lot dans un bac qui n'en a pas ;
 * [onFeeding] mène au choix de sa méthode.
 */
@Composable
public fun TodayScreen(
    viewModel: TodayViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    onRead: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(),
    onStock: (TankId) -> Unit = {},
    onFeeding: (TankId) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, viewModel) {
        // L'heure avance pendant que l'écran est ouvert : un repas arrive, le précédent passe à « pas encore noté ».
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                viewModel.refresh()
                delay(PiscaWaits.REFRESH)
            }
        }
    }
    LaunchedEffect(state.loaded) { if (state.loaded) onRead() }
    TodayContent(state, modifier, onSearch, onHelp, contentPadding, viewModel, onStock, onFeeding)
}

@Composable
public fun TodayContent(
    state: TodayUiState,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
    actions: DayActions = NoDayActions,
    onStock: (TankId) -> Unit = {},
    onFeeding: (TankId) -> Unit = {},
) {
    val clock = rememberWaterClock()
    // Un texte très grossi a besoin de tout l'écran : l'en-tête défile alors avec le reste.
    val pinned = !PiscaTheme.enlarged
    val header = @Composable { TodayHeader(state, clock, onSearch, onHelp) }
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (pinned) header()
            Column(Modifier.verticalScroll(rememberScrollState()).padding(contentPadding)) {
                if (!pinned) header()
                // Rien tant que la ferme n'est pas lue : un écran vide se lirait comme « tu n'as encore rien ».
                if (state.loaded) Farm(state, clock, actions, onStock, onFeeding)
            }
        }
        val day = state.day
        val notice = state.entry.notice
        if (day != null && notice != null) NoticeBar(day, notice, actions, Modifier.align(Alignment.BottomCenter).padding(contentPadding))
    }
    state.day?.let { OpenedMeal(it, state.entry, actions) }
}

/** La journée, puis les bacs. Sur un grand écran, deux colonnes ; sans bac ou en très gros texte, toujours une seule. */
@Composable
private fun Farm(
    state: TodayUiState,
    clock: WaterClock,
    actions: DayActions,
    onStock: (TankId) -> Unit,
    onFeeding: (TankId) -> Unit,
) {
    BoxWithConstraints(Modifier.besideBar().padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)) {
        // Une journée pas encore lue laisserait une colonne vide à gauche.
        val both = state.tanks.isNotEmpty() && (state.day != null || state.unreadable)
        if (both && !PiscaTheme.enlarged && maxWidth >= PiscaLayout.columnsFrom) {
            Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space6)) {
                Day(state, clock, actions, onStock, onFeeding, Modifier.weight(1f))
                Box(Modifier.weight(1f)) { Tanks(state, clock) }
            }
        } else {
            Column(Modifier.widthIn(max = PiscaLayout.proseMaxWidth), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6)) {
                if (state.unreadable || state.day != null) Day(state, clock, actions, onStock, onFeeding)
                if (state.tanks.isNotEmpty()) Tanks(state, clock)
            }
        }
    }
}

/** Les repas du jour ; au-dessus, de quoi réessayer si la dernière lecture a raté. */
@Composable
private fun Day(
    state: TodayUiState,
    clock: WaterClock,
    actions: DayActions,
    onStock: (TankId) -> Unit,
    onFeeding: (TankId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6)) {
        if (state.unreadable) Unreadable(actions::refresh)
        state.day?.let { DaySections(it, state.entry, actions, clock, onStock, onFeeding) }
        if (state.tanks.isEmpty() && !state.unreadable) {
            Text(stringResource(Res.string.today_no_tank), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Unreadable(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
        Text(
            stringResource(Res.string.today_unreadable),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Button(
            onRetry,
            Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical),
        ) { Text(stringResource(Res.string.today_retry)) }
    }
}

/** La ferme dans l'eau : son nom, et ce qu'elle a de bacs et d'eau. Avant la lecture, l'eau et le titre seuls. */
@Composable
private fun TodayHeader(
    state: TodayUiState,
    clock: WaterClock,
    onSearch: (() -> Unit)?,
    onHelp: (() -> Unit)?,
) {
    ScreenHeader(
        stringResource(Res.string.today_title),
        onSearch = onSearch,
        onHelp = onHelp,
        clock = clock,
    ) {
        if (!state.loaded) return@ScreenHeader
        Column(
            Modifier.padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
        ) {
            state.farmName?.let { Text(it, style = MaterialTheme.typography.titleLarge) }
            if (state.tanks.isNotEmpty()) {
                val count = pluralStringResource(Res.plurals.today_tank_count, state.tanks.size, state.tanks.size)
                Text(
                    stringResource(Res.string.today_summary, count, waterLiters(state.tanks.sumOf { it.volumeLiters })),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

/** Deux bacs par ligne ; un seul s'il est seul, ou si le texte est très grossi. */
@Composable
private fun Tanks(
    state: TodayUiState,
    clock: WaterClock,
) {
    val tanks = state.tanks
    val columns = if (PiscaTheme.enlarged) 1 else minOf(tanks.size, 2)
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
        Text(
            stringResource(Res.string.today_tanks),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        tanks.chunked(columns).forEach { row ->
            // Côte à côte, deux cartes ont la même hauteur, même si un nom passe à la ligne.
            Row(
                if (columns > 1) Modifier.height(IntrinsicSize.Max) else Modifier,
                horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
            ) {
                row.forEach { TankCard(it, it.id in state.stocked, state.day?.status(it.id), clock, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** [status] : l'état de son lot ; `null` tant que la journée n'est pas lue. */
@Composable
private fun TankCard(
    tank: Tank,
    stocked: Boolean,
    status: String?,
    clock: WaterClock,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurface),
    ) {
        Column(Modifier.fillMaxWidth().padding(PiscaSpacing.space3), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
            TankPicture(
                tank.shape,
                tank.type,
                stocked,
                // Sans hauteur dite, une carte large réserverait celle d'un dessin aussi large qu'elle, et resterait vide dessous.
                Modifier
                    .widthIn(max = PiscaComponentTokens.Welcome.picture)
                    .heightIn(max = PiscaComponentTokens.Welcome.picture / PiscaComponentTokens.TankTwin.ASPECT)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                clock = clock,
            )
            Text(tank.name, style = MaterialTheme.typography.titleMedium)
            Text(
                waterLiters(tank.volumeLiters),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            status?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/** L'état du lot d'un bac en une ligne, la même que dans Bacs. */
@Composable
private fun FarmDay.status(tank: TankId): String? =
    when (val day = tanks.find { it.tank.id == tank }) {
        is TankDay.Stocked -> {
            val stock = day.plan.stock
            val brief = stockInBrief(stock.fish.valueOrNull, (stock as? StockReading.Unknown)?.atLeast)
            batchInBrief(day.plan.batch.dayOn(readAt.date), brief)
        }

        is TankDay.UnknownSpecies -> {
            batchInBrief(day.batch.dayOn(readAt.date), stock = null)
        }

        is TankDay.Empty -> {
            stringResource(Res.string.today_no_batch)
        }

        null -> {
            null
        }
    }
