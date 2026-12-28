package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_cycle_no
import tech.foyang.pisca.feature.settings.resources.welcome_cycle_yes
import tech.foyang.pisca.feature.settings.resources.welcome_settled
import tech.foyang.pisca.feature.settings.resources.welcome_species_provisional
import tech.foyang.pisca.feature.settings.resources.welcome_tank_default_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding
import tech.foyang.pisca.feature.settings.resources.welcome_tank_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_remove
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type

/** Le nom, facultatif, et les réponses que le pack règle seul : celles qui n'ont qu'un choix possible. */
@Composable
internal fun FarmStep(
    state: WelcomeUiState,
    actions: WelcomeActions,
) {
    FarmName(state, actions::farmName)
    val country = state.selectedCountry?.takeIf { WelcomeStep.Country !in state.steps }
    val species = state.selectedSpecies?.takeIf { WelcomeStep.Species !in state.steps }
    if (country == null && species == null) return
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
        Label(Res.string.welcome_settled)
        if (country != null) Settled(country.title(), country.detail())
        if (species != null) {
            Settled(species.displayName(), if (species.provisional) stringResource(Res.string.welcome_species_provisional) else null)
        }
    }
}

@Composable
private fun Settled(
    title: String,
    detail: String?,
) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (detail != null) {
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Y répondre fait avancer : ce sont des boutons, pas des boutons radio. */
@Composable
internal fun CycleStep(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
) {
    val tankName = stringResource(Res.string.welcome_tank_default_name, 1)
    listOf(false, true).forEach { started ->
        Answer(
            text = stringResource(if (started) Res.string.welcome_cycle_yes else Res.string.welcome_cycle_no),
            onClick = {
                actions.cycleStarted(started)
                moves.next(tankName)
            },
        )
    }
}

@Composable
private fun Answer(
    text: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer),
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Box(Modifier.heightIn(min = PiscaLayout.touchTargetCritical).padding(PiscaSpacing.space5), Alignment.CenterStart) {
            Text(text, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Le bac ouvert. Ses dimensions d'abord ; le reste a une réponse par défaut. */
@Composable
internal fun TankStep(
    state: WelcomeUiState,
    actions: WelcomeActions,
    moves: WelcomeMoves,
) {
    val tank = state.tanks.getOrNull(state.tankIndex) ?: return
    val problems =
        state.problemsHere().filterIsInstance<WelcomeProblem.Tank>().flatMap { it.problems }
    val change: (TankDraft) -> Unit = { changed -> actions.changeTanks { it.replaced(state.tankIndex, changed) } }
    Choice(Res.string.welcome_tank_shape) { ShapeChoice(tank.shape) { change(tank.copy(shape = it)) } }
    Dimensions(tank.shape, problems, sliders = true) { change(tank.copy(shape = it)) }
    if (tank.shape !is TankShape.Known) VolumeProblem(problems)
    Choice(Res.string.welcome_tank_type) {
        Chips(TankType.entries, tank.type, { change(tank.copy(type = it)) }) { stringResource(it.label()) }
    }
    Choice(Res.string.welcome_tank_feeding) {
        Chips(offeredFeedingModes, tank.feedingMode, { change(tank.copy(feedingMode = it)) }) { stringResource(it.label()) }
    }
    OutlinedTextField(
        value = tank.name,
        onValueChange = { change(tank.copy(name = it)) },
        label = { Text(stringResource(Res.string.welcome_tank_name)) },
        isError = TankProblem.NameBlank in problems,
        supportingText = problems.message(TankProblem.NameBlank)?.let { { Text(it) } },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    if (state.tanks.size > 1) {
        TextButton(onClick = moves::removeTank, modifier = Modifier.heightIn(min = PiscaLayout.touchTargetMin)) {
            Text(stringResource(Res.string.welcome_tank_remove))
        }
    }
}
