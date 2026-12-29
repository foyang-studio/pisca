package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.ui.format.waterVolume
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding
import tech.foyang.pisca.feature.settings.resources.welcome_tank_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_remove
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type

/**
 * Un bac de l'accueil (US-02) : nom, type, forme et dimensions, mode des repas. Le volume s'affiche en
 * m³ arrondi au dixième et en litres (CA-02.1) ; chaque problème est dit sous le bac, en mots (CA-02.4).
 *
 * [onChange] reçoit ce qu'il faut changer, jamais un bac entier : celui de l'écran peut avoir une frappe de retard.
 */
@Composable
internal fun TankCard(
    tank: TankDraft,
    problems: List<TankProblem>,
    enabled: Boolean,
    onChange: ((TankDraft) -> TankDraft) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NameField(
                    value = tank.name,
                    onValueChange = { name -> onChange { it.copy(name = name) } },
                    label = stringResource(Res.string.welcome_tank_name),
                    note = problems.message(TankProblem.NameBlank),
                    isError = TankProblem.NameBlank in problems,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onRemove) {
                    Icon(PiscaIcons.Close, contentDescription = stringResource(Res.string.welcome_tank_remove))
                }
            }
            Label(Res.string.welcome_tank_type)
            Chips(TankType.entries, tank.type, { type -> onChange { it.copy(type = type) } }) { stringResource(it.label()) }
            Label(Res.string.welcome_tank_shape)
            ShapeChoice(tank.shape) { change -> onChange { it.copy(shape = change(it.shape)) } }
            Dimensions(tank.shape, problems) { change -> onChange { it.copy(shape = change(it.shape)) } }
            if (tank.shape !is TankShape.Known) VolumeProblem(problems)
            if (TankRules.liters(tank.shape) > 0) {
                Text(volume(tank.shape), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            Label(Res.string.welcome_tank_feeding)
            Chips(
                offeredFeedingModes,
                tank.feedingMode,
                { mode -> onChange { it.copy(feedingMode = mode) } },
            ) { stringResource(it.label()) }
        }
    }
}

/** Un volume hors bornes ne vient pas d'une seule dimension : il se dit sous elles toutes. */
@Composable
internal fun VolumeProblem(problems: List<TankProblem>) {
    val problem = problems.firstOrNull { it.isVolume() } ?: return
    Text(stringResource(problem.message()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

/** Un choix et son nom, serrés l'un contre l'autre. */
@Composable
internal fun Choice(
    label: StringResource,
    content: @Composable () -> Unit,
) {
    Column {
        Label(label)
        content()
    }
}

@Composable
internal fun Label(text: StringResource) {
    Text(stringResource(text), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/**
 * Un choix parmi quelques options, en puces qui passent à la ligne : à 200 %, des segments couperaient
 * leurs mots (« Rectangula-ire »).
 */
@Composable
internal fun <T> Chips(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}

/** « 12,0 m³ · 12 000 L d'eau » : le dixième de m³ est arrondi au plus proche (CA-02.1). */
@Composable
internal fun volume(shape: TankShape): String = waterVolume(TankRules.liters(shape))
