package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_tank_add_other
import tech.foyang.pisca.feature.settings.resources.welcome_tank_default_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_edit
import tech.foyang.pisca.feature.settings.resources.welcome_tank_unmeasured

/** La fin : les bacs décrits, chacun à rouvrir d'un toucher, la boîte de mesure facultative (US-03), puis « Commencer ». */
@Composable
internal fun ReadyStep(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
) {
    val clock = rememberWaterClock()
    val wrong = state.problems.filterIsInstance<WelcomeProblem.Tank>().map { it.index }
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
        state.tanks.forEachIndexed { index, tank -> ReadyTank(tank, index in wrong, clock) { moves.openTank(index) } }
        val name = stringResource(Res.string.welcome_tank_default_name, state.tanks.size + 1)
        OutlinedButton(onClick = { moves.newTank(name) }, modifier = Modifier.heightIn(min = PiscaLayout.touchTargetMin)) {
            Icon(PiscaIcons.Add, contentDescription = null)
            Text(stringResource(Res.string.welcome_tank_add_other), modifier = Modifier.padding(start = PiscaSpacing.space2))
        }
    }
    MeasuringBox(state, actions::measuringBox)
}

@Composable
private fun ReadyTank(
    tank: TankDraft,
    wrong: Boolean,
    clock: WaterClock,
    onOpen: () -> Unit,
) {
    val edit = stringResource(Res.string.welcome_tank_edit, tank.name)
    OutlinedCard(
        onClick = onOpen,
        modifier =
            Modifier.fillMaxWidth().semantics {
                onClick(label = edit) {
                    onOpen()
                    true
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(PiscaSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
        ) {
            if (!PiscaTheme.enlarged) {
                TankPicture(tank.shape, tank.type, Modifier.width(PiscaComponentTokens.Welcome.pictureCard), clock = clock)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Text(tank.name, style = MaterialTheme.typography.titleMedium)
                val measured = TankRules.liters(tank.shape) > 0
                Text(
                    text = if (measured) volume(tank.shape) else stringResource(Res.string.welcome_tank_unmeasured),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (wrong) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(PiscaIcons.ChevronRight, contentDescription = null)
        }
    }
}
