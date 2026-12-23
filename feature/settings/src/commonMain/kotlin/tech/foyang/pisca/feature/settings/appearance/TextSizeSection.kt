package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.type.PiscaTextSizes
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_text_large
import tech.foyang.pisca.feature.settings.resources.appearance_text_size
import tech.foyang.pisca.feature.settings.resources.appearance_text_size_capped
import tech.foyang.pisca.feature.settings.resources.appearance_text_size_real
import tech.foyang.pisca.feature.settings.resources.appearance_text_size_value
import tech.foyang.pisca.feature.settings.resources.appearance_text_small
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * La taille du texte (CA-01b.3) : un curseur à six crans entre un petit et un grand « A », le
 * pourcentage à droite, et la taille réelle, cumulée avec celle du téléphone, plafonnée à 200 %.
 */
@Composable
internal fun TextSizeSection(
    percent: Int,
    highlighted: Boolean,
    onChange: (Int) -> Unit,
) {
    val steps = PiscaTextSizes.stepsPercent
    val index = steps.indices.minBy { abs(steps[it] - percent) }
    val value = stringResource(Res.string.appearance_text_size_value, percent)
    // Un cran par taille : les crans intérieurs sont les pas du curseur, les deux bouts n'en sont pas.
    val slider = remember(steps) { SliderState(index.toFloat(), steps.size - 2, 0f..steps.lastIndex.toFloat()) }
    LaunchedEffect(index) { slider.value = index.toFloat() }
    AppearanceSection(stringResource(Res.string.appearance_text_size), highlighted) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Text(stringResource(Res.string.appearance_text_small), style = MaterialTheme.typography.labelMedium)
            Slider(
                state = slider,
                onValueChange = { moved ->
                    slider.value = moved
                    onChange(steps[moved.roundToInt().coerceIn(steps.indices)])
                },
                modifier = Modifier.weight(1f).semantics { stateDescription = value },
            )
            Text(stringResource(Res.string.appearance_text_large), style = MaterialTheme.typography.titleLarge)
            Text(value, style = MaterialTheme.typography.titleSmall)
        }
        val phone = (LocalDensity.current.fontScale * PERCENT).roundToInt()
        val total = percent * phone / PERCENT.roundToInt()
        Text(
            stringResource(Res.string.appearance_text_size_real, percent, phone, total),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (total > PiscaTextSizes.maxCombinedPercent) {
            Text(
                stringResource(Res.string.appearance_text_size_capped, PiscaTextSizes.maxCombinedPercent),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val PERCENT = 100f
