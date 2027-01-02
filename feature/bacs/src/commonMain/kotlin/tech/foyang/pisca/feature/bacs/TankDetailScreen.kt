package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.ui.format.waterVolume
import tech.foyang.pisca.core.ui.screen.LocalSideInset
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.ScreenTitle
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_back
import tech.foyang.pisca.feature.bacs.resources.bacs_empty
import tech.foyang.pisca.feature.bacs.resources.bacs_empty_action
import tech.foyang.pisca.feature.bacs.resources.bacs_empty_detail
import tech.foyang.pisca.feature.bacs.resources.bacs_missing
import tech.foyang.pisca.feature.bacs.resources.bacs_missing_detail
import tech.foyang.pisca.feature.bacs.resources.bacs_retry
import tech.foyang.pisca.feature.bacs.resources.bacs_tank
import tech.foyang.pisca.feature.bacs.resources.bacs_unreadable

/**
 * La fiche d'un bac.
 *
 * @param onBack `null` quand la liste est à côté d'elle.
 * @param low la fiche n'a que la moitié basse d'un appareil posé à plat : le bac à gauche, ce qu'on en sait à droite.
 */
@Composable
public fun TankDetailScreen(
    viewModel: TankDetailViewModel,
    onBack: (() -> Unit)?,
    onStock: () -> Unit,
    onSearch: (() -> Unit)?,
    onHelp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    low: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Aussi au retour dans l'app : le jour a pu changer.
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }
    TankDetailContent(state, modifier, onBack, onStock, viewModel::refresh, onSearch, onHelp, contentPadding, low)
}

@Composable
public fun TankDetailContent(
    state: TankDetailUiState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onStock: () -> Unit = {},
    onRetry: () -> Unit = {},
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(),
    low: Boolean = false,
) {
    val clock = rememberWaterClock()
    if (low && state is TankDetailUiState.Ready) {
        LowSheet(state.sheet, clock, onStock, modifier)
        return
    }
    val overview = (state as? TankDetailUiState.Ready)?.sheet?.overview
    val header =
        @Composable {
            ScreenHeader(overview?.tank?.name ?: stringResource(Res.string.bacs_tank), Modifier, onBack, onSearch, onHelp, clock) {
                overview?.let { TankInWater(it.tank, stocked = it.current != null, clock) }
            }
        }
    // Le dessin prend trop de place pour rester en haut : l'en-tête défile toujours avec la fiche.
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding)) {
        header()
        when (state) {
            TankDetailUiState.Loading -> {
                // Rien : une phrase affichée un instant se lirait comme une réponse.
            }

            TankDetailUiState.Unreadable -> {
                Notice(stringResource(Res.string.bacs_unreadable), null, stringResource(Res.string.bacs_retry), onRetry)
            }

            TankDetailUiState.Missing -> {
                Missing(onBack)
            }

            is TankDetailUiState.Ready -> {
                Sheet(state.sheet, onStock)
            }
        }
    }
}

/** Le bac reste sous les yeux, et ce qu'on en sait défile à côté de lui. */
@Composable
private fun LowSheet(
    sheet: TankSheet,
    clock: WaterClock,
    onStock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val overview = sheet.overview
    Row(modifier.fillMaxSize()) {
        WaterScene(clock, Modifier.weight(1f).fillMaxHeight()) {
            Column(Modifier.verticalScroll(rememberScrollState()).besideBar().padding(top = PiscaSpacing.space4)) {
                ScreenTitle(overview.tank.name)
                TankInWater(overview.tank, stocked = overview.current != null, clock)
            }
        }
        CompositionLocalProvider(LocalSideInset provides PiscaSpacing.space0) {
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) { Sheet(sheet, onStock) }
        }
    }
}

@Composable
private fun TankInWater(
    tank: Tank,
    stocked: Boolean,
    clock: WaterClock,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4)) {
        Text(waterVolume(tank.volumeLiters), style = MaterialTheme.typography.bodyLarge)
        if (!PiscaTheme.enlarged) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TankPicture(
                    tank.shape,
                    tank.type,
                    stocked,
                    // Jamais plus petit que dans la liste, dont aucune vue n'est plus large que cela.
                    Modifier.widthIn(max = PiscaComponentTokens.TankPanes.listMax).fillMaxWidth(),
                    onWater = true,
                    clock = clock,
                )
            }
        }
    }
}

@Composable
private fun Missing(onBack: (() -> Unit)?) {
    val title = stringResource(Res.string.bacs_missing)
    val detail = stringResource(Res.string.bacs_missing_detail)
    Notice(title, detail, stringResource(Res.string.bacs_back).takeIf { onBack != null }, onBack ?: {})
}

@Composable
private fun Sheet(
    sheet: TankSheet,
    onStock: () -> Unit,
) {
    val current = sheet.overview.current
    if (current == null) {
        Notice(
            stringResource(Res.string.bacs_empty),
            stringResource(Res.string.bacs_empty_detail),
            stringResource(Res.string.bacs_empty_action),
            onStock,
        )
    }
    Column(
        Modifier
            .besideBar()
            .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
            .widthIn(max = PiscaLayout.proseMaxWidth),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
    ) {
        if (current != null) BatchSection(current)
        MealSection(sheet)
        if (current != null) EventSection(sheet, current.today)
    }
}
