package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.ui.screen.HeaderStrip
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.ScreenTitle
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_country
import tech.foyang.pisca.feature.settings.resources.welcome_cycle
import tech.foyang.pisca.feature.settings.resources.welcome_intro
import tech.foyang.pisca.feature.settings.resources.welcome_ready
import tech.foyang.pisca.feature.settings.resources.welcome_ready_intro
import tech.foyang.pisca.feature.settings.resources.welcome_species
import tech.foyang.pisca.feature.settings.resources.welcome_step
import tech.foyang.pisca.feature.settings.resources.welcome_tank_again
import tech.foyang.pisca.feature.settings.resources.welcome_tank_first
import tech.foyang.pisca.feature.settings.resources.welcome_tank_measure
import tech.foyang.pisca.feature.settings.resources.welcome_title

/** La question posée, dans l'eau : le titre de l'écran. */
@Composable
internal fun WelcomeUiState.title(): String =
    stringResource(
        when (step) {
            WelcomeStep.Farm -> Res.string.welcome_title
            WelcomeStep.Country -> Res.string.welcome_country
            WelcomeStep.Species -> Res.string.welcome_species
            WelcomeStep.Cycle -> Res.string.welcome_cycle
            WelcomeStep.Tank -> if (tankIndex == 0) Res.string.welcome_tank_first else Res.string.welcome_tank_again
            WelcomeStep.Ready -> Res.string.welcome_ready
        },
    )

/** La place laissée à l'en-tête : le bac en grand, à côté de son volume, ou sans même le titre. */
internal enum class HeaderRoom { Full, Compact, Keyboard }

/** Clavier ouvert, le bac et son volume passent avant le titre, déjà lu. */
private fun WelcomeUiState.tankOnly(room: HeaderRoom): Boolean = room == HeaderRoom.Keyboard && step == WelcomeStep.Tank

/** L'en-tête d'eau de l'accueil. Sur l'écran du bac, il montre le bac et son volume, à mesure de la saisie. */
@Composable
internal fun WelcomeHeader(
    state: WelcomeUiState,
    title: String,
    actions: WelcomeActions,
    moves: WelcomeMoves,
    room: HeaderRoom,
    clock: WaterClock,
) {
    ScreenHeader(title.takeUnless { state.tankOnly(room) }, Modifier, state.back(moves), actions::search, actions::help, clock) {
        StepInWater(state, room, clock)
    }
}

/** La ligne qui reste quand l'en-tête défile : la flèche et les icônes. Une question est trop longue pour elle. */
@Composable
internal fun WelcomeStrip(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
) = HeaderStrip(null, state.back(moves), actions::search, actions::help)

/** La question et le bac, sous [WelcomeStrip]. */
@Composable
internal fun WelcomeWater(
    state: WelcomeUiState,
    title: String,
    room: HeaderRoom,
    clock: WaterClock,
) {
    WaterScene(clock, Modifier.fillMaxWidth()) {
        if (!state.tankOnly(room)) ScreenTitle(title)
        StepInWater(state, room, clock)
    }
}

private fun WelcomeUiState.back(moves: WelcomeMoves): (() -> Unit)? = if (step == WelcomeStep.Farm) null else moves::back

@Composable
private fun StepInWater(
    state: WelcomeUiState,
    room: HeaderRoom,
    clock: WaterClock,
) {
    Column(
        modifier = Modifier.padding(horizontal = PiscaLayout.marginCompact).padding(bottom = PiscaSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        when (state.step) {
            WelcomeStep.Farm -> Text(stringResource(Res.string.welcome_intro), style = MaterialTheme.typography.bodyLarge)
            WelcomeStep.Ready -> Text(stringResource(Res.string.welcome_ready_intro), style = MaterialTheme.typography.bodyLarge)
            WelcomeStep.Tank -> state.tanks.getOrNull(state.tankIndex)?.let { TankInWater(it, room != HeaderRoom.Full, clock) }
            else -> Unit
        }
        if (room == HeaderRoom.Full || state.step != WelcomeStep.Tank) {
            Text(
                stringResource(Res.string.welcome_step, state.steps.indexOf(state.step) + 1, state.steps.size),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** Le bac et son volume : l'un sous l'autre, ou côte à côte quand la place manque. */
@Composable
private fun TankInWater(
    tank: TankDraft,
    compact: Boolean,
    clock: WaterClock,
) {
    if (compact) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            TankVolume(tank, Modifier.weight(1f))
            TankPicture(
                shape = tank.shape,
                type = tank.type,
                stocked = true,
                modifier = Modifier.width(PiscaComponentTokens.Welcome.pictureCompact),
                onWater = true,
                clock = clock,
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            TankVolume(tank)
            TankPicture(
                shape = tank.shape,
                type = tank.type,
                stocked = true,
                modifier = Modifier.width(PiscaComponentTokens.Welcome.picture).align(Alignment.CenterHorizontally),
                onWater = true,
                clock = clock,
            )
        }
    }
}

@Composable
private fun TankVolume(
    tank: TankDraft,
    modifier: Modifier = Modifier,
) {
    val measured = TankRules.liters(tank.shape) > 0
    Text(
        text = if (measured) volume(tank.shape) else stringResource(Res.string.welcome_tank_measure),
        style = if (measured) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
        modifier = modifier,
    )
}
