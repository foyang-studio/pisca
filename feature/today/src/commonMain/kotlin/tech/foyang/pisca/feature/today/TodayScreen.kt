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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.format.waterLiters
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_next
import tech.foyang.pisca.feature.today.resources.today_summary
import tech.foyang.pisca.feature.today.resources.today_tank_count
import tech.foyang.pisca.feature.today.resources.today_tanks
import tech.foyang.pisca.feature.today.resources.today_title

/**
 * [onRead] est appelé quand la ferme et ses bacs sont lus : avant, l'écran n'a que son titre. [contentPadding] est la place que
 * la barre cache : le bout du défilement s'arrête au-dessus d'elle.
 *
 * Aujourd'hui, tel que M1 peut le tenir : la ferme et les bacs enregistrés à l'accueil, et une phrase qui
 * dit ce qui n'est pas encore là. La journée (repas, tâches, conseiller) arrive en M2.
 */
@Composable
public fun TodayScreen(
    viewModel: TodayViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    onRead: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }
    LaunchedEffect(state.loaded) { if (state.loaded) onRead() }
    TodayContent(state, modifier, onSearch, onHelp, contentPadding)
}

@Composable
public fun TodayContent(
    state: TodayUiState,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val clock = rememberWaterClock()
    // Un texte très grossi a besoin de tout l'écran : l'en-tête défile alors avec le reste.
    val pinned = !PiscaTheme.enlarged
    val header = @Composable { TodayHeader(state, clock, onSearch, onHelp) }
    Column(modifier.fillMaxSize()) {
        if (pinned) header()
        Column(Modifier.verticalScroll(rememberScrollState()).padding(contentPadding)) {
            if (!pinned) header()
            // Rien tant que la ferme n'est pas lue : cette phrase seule se lirait comme « tu n'as encore rien ».
            if (state.loaded) Farm(state.tanks, state.stocked, clock)
        }
    }
}

/** Les bacs, puis ce qui vient. Sur un grand écran, deux colonnes ; en très gros texte, toujours une seule. */
@Composable
private fun Farm(
    tanks: List<Tank>,
    stocked: Set<TankId>,
    clock: WaterClock,
) {
    BoxWithConstraints(Modifier.besideBar().padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)) {
        if (tanks.isNotEmpty() && !PiscaTheme.enlarged && maxWidth >= PiscaLayout.columnsFrom) {
            Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space6)) {
                Box(Modifier.weight(1f)) { Tanks(tanks, stocked, clock) }
                Box(Modifier.weight(1f)) { Next() }
            }
        } else {
            Column(Modifier.widthIn(max = PiscaLayout.proseMaxWidth), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6)) {
                if (tanks.isNotEmpty()) Tanks(tanks, stocked, clock)
                Next()
            }
        }
    }
}

@Composable
private fun Next() {
    Text(
        stringResource(Res.string.today_next),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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
    tanks: List<Tank>,
    stocked: Set<TankId>,
    clock: WaterClock,
) {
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
                row.forEach { TankCard(it, it.id in stocked, clock, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun TankCard(
    tank: Tank,
    stocked: Boolean,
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
                Modifier.widthIn(max = PiscaComponentTokens.Welcome.picture).fillMaxWidth().align(Alignment.CenterHorizontally),
                clock = clock,
            )
            Text(tank.name, style = MaterialTheme.typography.titleMedium)
            Text(
                waterLiters(tank.volumeLiters),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
