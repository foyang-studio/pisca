package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.format.waterVolume
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_no_batch
import tech.foyang.pisca.feature.bacs.resources.bacs_none
import tech.foyang.pisca.feature.bacs.resources.bacs_none_action
import tech.foyang.pisca.feature.bacs.resources.bacs_none_detail
import tech.foyang.pisca.feature.bacs.resources.bacs_retry
import tech.foyang.pisca.feature.bacs.resources.bacs_title
import tech.foyang.pisca.feature.bacs.resources.bacs_unreadable

/**
 * La liste des bacs. [contentPadding] est la place que la barre cache : le bout du défilement s'arrête au-dessus d'elle.
 *
 * @param beside sur un grand écran, le bac dont la fiche est ouverte à côté de la liste ; sa vue est marquée.
 * @param columns les bacs par rangée : deux quand la liste n'a que la moitié haute d'un appareil posé à plat.
 */
@Composable
public fun TanksScreen(
    viewModel: TanksViewModel,
    onOpen: (TankId) -> Unit,
    onDescribeTank: () -> Unit,
    onSearch: (() -> Unit)?,
    onHelp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    beside: TankId? = null,
    columns: Int = 1,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Aussi au retour dans l'app : le jour a pu changer.
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }
    TanksContent(state, modifier, onOpen, onDescribeTank, viewModel::refresh, onSearch, onHelp, contentPadding, beside, columns)
}

@Composable
public fun TanksContent(
    state: TanksUiState,
    modifier: Modifier = Modifier,
    onOpen: (TankId) -> Unit = {},
    onDescribeTank: () -> Unit = {},
    onRetry: () -> Unit = {},
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
    beside: TankId? = null,
    columns: Int = 1,
) {
    // Un texte très grossi a besoin de tout l'écran : l'en-tête défile alors avec le reste.
    val pinned = !PiscaTheme.enlarged
    // L'eau de l'en-tête attend : une seule vue vit à la fois, et c'est un bac.
    val still = rememberWaterClock(running = false)
    val header = @Composable { ScreenHeader(stringResource(Res.string.bacs_title), onSearch = onSearch, onHelp = onHelp, clock = still) }
    val list = rememberLazyListState()
    val central by remember(list) { derivedStateOf { list.layoutInfo.centralTank() } }
    Column(modifier.fillMaxSize()) {
        if (pinned) header()
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding) {
            if (!pinned) item { header() }
            when (state) {
                TanksUiState.Loading -> {
                    // Rien : une phrase affichée un instant se lirait comme « tu n'as aucun bac ».
                }

                TanksUiState.Unreadable -> {
                    item { Notice(stringResource(Res.string.bacs_unreadable), null, stringResource(Res.string.bacs_retry), onRetry) }
                }

                is TanksUiState.Ready -> {
                    if (state.tanks.isEmpty()) item { NoTank(onDescribeTank) }
                    items(state.tanks.chunked(columns), key = { it.key }) { row ->
                        Row(Modifier.besideBar()) {
                            for (overview in row) {
                                val id = overview.tank.id
                                // À côté d'une fiche, c'est elle qui vit : la liste attend.
                                val alive = beside == null && id == central
                                TankView(overview, alive, shown = id == beside, Modifier.weight(1f)) { onOpen(id) }
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

/** Une rangée se reconnaît à son premier bac. */
private val List<TankOverview>.key: String get() = first().tank.id.value

@Composable
private fun NoTank(onDescribeTank: () -> Unit) {
    Notice(
        stringResource(Res.string.bacs_none),
        stringResource(Res.string.bacs_none_detail),
        stringResource(Res.string.bacs_none_action),
        onDescribeTank,
    )
}

/** Un bac sous l'eau, en grand, et son lot dessous. Toute la vue se touche. */
@Composable
private fun TankView(
    overview: TankOverview,
    alive: Boolean,
    shown: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tank = overview.tank
    val clock = rememberWaterClock(running = alive)
    Card(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                .semantics { if (shown) selected = true },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurface),
        border = if (shown) BorderStroke(PiscaStroke.emphasis, MaterialTheme.colorScheme.primary) else null,
    ) {
        WaterScene(clock, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                TankPicture(tank.shape, tank.type, overview.current != null, Modifier.fillMaxWidth(), onWater = true, clock = clock)
                Text(tank.name, style = MaterialTheme.typography.titleLarge)
                Text(waterVolume(tank.volumeLiters), style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(
            overview.current?.let { inBrief(it) } ?: stringResource(Res.string.bacs_no_batch),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = PiscaSpacing.space4, vertical = PiscaSpacing.space3),
        )
    }
}
