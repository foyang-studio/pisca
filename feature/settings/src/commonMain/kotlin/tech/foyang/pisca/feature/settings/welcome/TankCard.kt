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
import androidx.compose.material3.OutlinedTextField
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
import tech.foyang.pisca.feature.settings.resources.welcome_empty_depth
import tech.foyang.pisca.feature.settings.resources.welcome_empty_diameter
import tech.foyang.pisca.feature.settings.resources.welcome_empty_length
import tech.foyang.pisca.feature.settings.resources.welcome_empty_volume
import tech.foyang.pisca.feature.settings.resources.welcome_empty_width
import tech.foyang.pisca.feature.settings.resources.welcome_tank_depth
import tech.foyang.pisca.feature.settings.resources.welcome_tank_diameter
import tech.foyang.pisca.feature.settings.resources.welcome_tank_feeding
import tech.foyang.pisca.feature.settings.resources.welcome_tank_length
import tech.foyang.pisca.feature.settings.resources.welcome_tank_name
import tech.foyang.pisca.feature.settings.resources.welcome_tank_remove
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_known
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_rectangular
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_round
import tech.foyang.pisca.feature.settings.resources.welcome_tank_type
import tech.foyang.pisca.feature.settings.resources.welcome_tank_volume_liters
import tech.foyang.pisca.feature.settings.resources.welcome_tank_width

/**
 * Un bac de l'accueil (US-02) : nom, type, forme et dimensions, mode des repas. Le volume s'affiche en
 * m³ arrondi au dixième et en litres (CA-02.1) ; chaque problème est dit sous le bac, en mots (CA-02.4).
 */
@Composable
internal fun TankCard(
    tank: TankDraft,
    problems: List<TankProblem>,
    onChange: (TankDraft) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = tank.name,
                    onValueChange = { onChange(tank.copy(name = it)) },
                    label = { Text(stringResource(Res.string.welcome_tank_name)) },
                    isError = TankProblem.NameBlank in problems,
                    supportingText = problems.message(TankProblem.NameBlank)?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onRemove) {
                    Icon(PiscaIcons.Close, contentDescription = stringResource(Res.string.welcome_tank_remove))
                }
            }
            Label(Res.string.welcome_tank_type)
            Chips(TankType.entries, tank.type, { onChange(tank.copy(type = it)) }) { stringResource(it.label()) }
            Label(Res.string.welcome_tank_shape)
            ShapeChoice(tank.shape) { onChange(tank.copy(shape = it)) }
            Dimensions(tank.shape, problems) { onChange(tank.copy(shape = it)) }
            // Un volume hors bornes ne vient pas d'une seule dimension : il se dit sous elles toutes.
            if (tank.shape !is TankShape.Known) {
                problems.firstOrNull { it.isVolume() }?.let { problem ->
                    Text(
                        stringResource(problem.message()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            if (TankRules.liters(tank.shape) > 0) {
                Text(volume(tank.shape), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            Label(Res.string.welcome_tank_feeding)
            Chips(offeredFeedingModes, tank.feedingMode, { onChange(tank.copy(feedingMode = it)) }) { stringResource(it.label()) }
        }
    }
}

@Composable
private fun ShapeChoice(
    shape: TankShape,
    onChange: (TankShape) -> Unit,
) {
    val kinds = listOf(Res.string.welcome_tank_shape_rectangular, Res.string.welcome_tank_shape_round, Res.string.welcome_tank_shape_known)
    val current =
        when (shape) {
            is TankShape.Rectangular -> 0
            is TankShape.Round -> 1
            is TankShape.Known -> 2
        }
    Chips(kinds.indices.toList(), current, { kind -> onChange(shape.convertedTo(kind)) }) { stringResource(kinds[it]) }
}

/** Changer de forme garde la hauteur d'eau déjà saisie. */
private fun TankShape.convertedTo(kind: Int): TankShape {
    val depth =
        when (this) {
            is TankShape.Rectangular -> waterDepthCm
            is TankShape.Round -> waterDepthCm
            is TankShape.Known -> 0
        }
    return when (kind) {
        0 -> this as? TankShape.Rectangular ?: TankShape.Rectangular(0, 0, depth)
        1 -> this as? TankShape.Round ?: TankShape.Round(0, depth)
        else -> this as? TankShape.Known ?: TankShape.Known(0)
    }
}

@Composable
private fun Dimensions(
    shape: TankShape,
    problems: List<TankProblem>,
    onChange: (TankShape) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        when (shape) {
            is TankShape.Rectangular -> {
                Field(
                    shape.lengthCm,
                    Res.string.welcome_tank_length,
                    problems.message(TankProblem.LengthNotPositive),
                    Res.string.welcome_empty_length,
                ) { onChange(shape.copy(lengthCm = it)) }
                Field(
                    shape.widthCm,
                    Res.string.welcome_tank_width,
                    problems.message(TankProblem.WidthNotPositive),
                    Res.string.welcome_empty_width,
                ) { onChange(shape.copy(widthCm = it)) }
                Field(
                    shape.waterDepthCm,
                    Res.string.welcome_tank_depth,
                    problems.message(TankProblem.WaterDepthNotPositive),
                    Res.string.welcome_empty_depth,
                ) {
                    onChange(shape.copy(waterDepthCm = it))
                }
            }

            is TankShape.Round -> {
                Field(
                    shape.diameterCm,
                    Res.string.welcome_tank_diameter,
                    problems.message(TankProblem.DiameterNotPositive),
                    Res.string.welcome_empty_diameter,
                ) {
                    onChange(shape.copy(diameterCm = it))
                }
                Field(
                    shape.waterDepthCm,
                    Res.string.welcome_tank_depth,
                    problems.message(TankProblem.WaterDepthNotPositive),
                    Res.string.welcome_empty_depth,
                ) {
                    onChange(shape.copy(waterDepthCm = it))
                }
            }

            is TankShape.Known -> {
                Field(
                    shape.volumeLiters.toInt(),
                    Res.string.welcome_tank_volume_liters,
                    problems.firstOrNull { it.isVolume() }?.let { problem ->
                        stringResource(problem.message())
                    },
                    Res.string.welcome_empty_volume,
                ) {
                    onChange(TankShape.Known(it.toLong()))
                }
            }
        }
    }
}

@Composable
private fun Field(
    value: Int,
    label: StringResource,
    error: String?,
    whenEmpty: StringResource,
    onChange: (Int) -> Unit,
) {
    NumberField(value, onChange, stringResource(label), error, stringResource(whenEmpty), Modifier.fillMaxWidth())
}

@Composable
private fun Label(text: StringResource) {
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
private fun volume(shape: TankShape): String = waterVolume(TankRules.liters(shape))

/** Le message de [problem] s'il est signalé ; `null` sinon. */
@Composable
private fun List<TankProblem>.message(problem: TankProblem): String? = if (problem in this) stringResource(problem.message()) else null
