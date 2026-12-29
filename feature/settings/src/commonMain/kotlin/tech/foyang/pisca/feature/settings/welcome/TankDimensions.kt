package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_empty_depth
import tech.foyang.pisca.feature.settings.resources.welcome_empty_diameter
import tech.foyang.pisca.feature.settings.resources.welcome_empty_length
import tech.foyang.pisca.feature.settings.resources.welcome_empty_volume
import tech.foyang.pisca.feature.settings.resources.welcome_empty_width
import tech.foyang.pisca.feature.settings.resources.welcome_tank_depth
import tech.foyang.pisca.feature.settings.resources.welcome_tank_diameter
import tech.foyang.pisca.feature.settings.resources.welcome_tank_diameter_hint
import tech.foyang.pisca.feature.settings.resources.welcome_tank_length
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_known
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_rectangular
import tech.foyang.pisca.feature.settings.resources.welcome_tank_shape_round
import tech.foyang.pisca.feature.settings.resources.welcome_tank_volume_liters
import tech.foyang.pisca.feature.settings.resources.welcome_tank_width
import kotlin.math.roundToInt

@Composable
internal fun ShapeChoice(
    shape: TankShape,
    onChange: ((TankShape) -> TankShape) -> Unit,
) {
    val kinds = listOf(Res.string.welcome_tank_shape_rectangular, Res.string.welcome_tank_shape_round, Res.string.welcome_tank_shape_known)
    val current =
        when (shape) {
            is TankShape.Rectangular -> 0
            is TankShape.Round -> 1
            is TankShape.Known -> 2
        }
    Chips(kinds.indices.toList(), current, { kind -> onChange { it.convertedTo(kind) } }) { stringResource(kinds[it]) }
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

/** Une mesure ne change que la forme où elle a été écrite : si la forme a changé entre-temps, elle ne compte plus. */
private fun TankShape.rectangular(change: TankShape.Rectangular.() -> TankShape): TankShape =
    if (this is TankShape.Rectangular) change() else this

private fun TankShape.round(change: TankShape.Round.() -> TankShape): TankShape = if (this is TankShape.Round) change() else this

/**
 * Les dimensions de [shape]. Avec [sliders], un curseur donne l'ordre de grandeur d'un geste ; la valeur exacte s'écrit
 * toujours au clavier (ADR-016 §5).
 */
@Composable
internal fun Dimensions(
    shape: TankShape,
    problems: List<TankProblem>,
    sliders: Boolean = false,
    onChange: ((TankShape) -> TankShape) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        when (shape) {
            is TankShape.Rectangular -> {
                Field(
                    shape.lengthCm,
                    Res.string.welcome_tank_length,
                    SPAN_MAX_CM.takeIf { sliders },
                    problems.message(TankProblem.LengthNotPositive),
                    Res.string.welcome_empty_length,
                ) { cm -> onChange { it.rectangular { copy(lengthCm = cm) } } }
                Field(
                    shape.widthCm,
                    Res.string.welcome_tank_width,
                    SPAN_MAX_CM.takeIf { sliders },
                    problems.message(TankProblem.WidthNotPositive),
                    Res.string.welcome_empty_width,
                ) { cm -> onChange { it.rectangular { copy(widthCm = cm) } } }
                DepthField(shape.waterDepthCm, problems, sliders) { cm -> onChange { it.rectangular { copy(waterDepthCm = cm) } } }
            }

            is TankShape.Round -> {
                Field(
                    shape.diameterCm,
                    Res.string.welcome_tank_diameter,
                    SPAN_MAX_CM.takeIf { sliders },
                    problems.message(TankProblem.DiameterNotPositive),
                    Res.string.welcome_empty_diameter,
                ) { cm -> onChange { it.round { copy(diameterCm = cm) } } }
                Text(
                    stringResource(Res.string.welcome_tank_diameter_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DepthField(shape.waterDepthCm, problems, sliders) { cm -> onChange { it.round { copy(waterDepthCm = cm) } } }
            }

            is TankShape.Known -> {
                Field(
                    shape.volumeLiters.toInt(),
                    Res.string.welcome_tank_volume_liters,
                    VOLUME_MAX_LITERS.takeIf { sliders },
                    problems.firstOrNull { it.isVolume() }?.let { problem ->
                        stringResource(problem.message())
                    },
                    Res.string.welcome_empty_volume,
                ) { liters -> onChange { if (it is TankShape.Known) TankShape.Known(liters.toLong()) else it } }
            }
        }
    }
}

@Composable
private fun DepthField(
    depthCm: Int,
    problems: List<TankProblem>,
    sliders: Boolean,
    onChange: (Int) -> Unit,
) = Field(
    depthCm,
    Res.string.welcome_tank_depth,
    DEPTH_MAX_CM.takeIf { sliders },
    problems.message(TankProblem.WaterDepthNotPositive),
    Res.string.welcome_empty_depth,
    onChange,
)

/** Un nombre à écrire et, si [sliderMax] est donné, son curseur : le nombre écrit peut dépasser le bout du curseur. */
@Composable
private fun Field(
    value: Int,
    label: StringResource,
    sliderMax: Int?,
    error: String?,
    whenEmpty: StringResource,
    onChange: (Int) -> Unit,
) {
    val name = stringResource(label)
    val field: @Composable (Modifier) -> Unit = { NumberField(value, onChange, name, error, stringResource(whenEmpty), it) }
    when {
        sliderMax == null -> {
            field(Modifier.fillMaxWidth())
        }

        // Un message d'erreur, ou un texte très grossi, demande toute la largeur.
        PiscaTheme.enlarged -> {
            field(Modifier.fillMaxWidth())
            MeasureSlider(value, name, sliderMax, Modifier.fillMaxWidth(), onChange)
        }

        else -> {
            Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3), verticalAlignment = Alignment.CenterVertically) {
                field(Modifier.weight(FIELD_WEIGHT))
                MeasureSlider(value, name, sliderMax, Modifier.weight(1f), onChange)
            }
        }
    }
}

@Composable
private fun MeasureSlider(
    value: Int,
    name: String,
    max: Int,
    modifier: Modifier,
    onChange: (Int) -> Unit,
) {
    val step = max / SLIDER_STEPS
    val state = remember(max) { SliderState(trackRange = 0f..max.toFloat()) }
    // Le nombre écrit fait foi : le curseur le suit, et s'arrête au bout s'il le dépasse.
    SideEffect { state.value = value.coerceAtMost(max).toFloat() }
    Slider(
        state = state,
        onValueChange = { onChange((it / step).roundToInt() * step) },
        modifier = modifier.semantics { contentDescription = name },
    )
}

/** Le bout des curseurs, pas une limite : 10 m de côté, 2 m d'eau, 10 000 L. Au-delà, le nombre s'écrit. */
private const val SPAN_MAX_CM = 1_000
private const val DEPTH_MAX_CM = 200
private const val VOLUME_MAX_LITERS = 10_000

/** Cent crans : 10 cm de côté, 2 cm d'eau, 100 L. */
private const val SLIDER_STEPS = 100
private const val FIELD_WEIGHT = 1.4f

/** Le message de [problem] s'il est signalé ; `null` sinon. */
@Composable
internal fun List<TankProblem>.message(problem: TankProblem): String? = if (problem in this) stringResource(problem.message()) else null
