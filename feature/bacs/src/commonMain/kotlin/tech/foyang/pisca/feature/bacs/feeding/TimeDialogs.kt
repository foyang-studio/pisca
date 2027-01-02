package tech.foyang.pisca.feature.bacs.feeding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.FieldPair
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.input.AmountField
import tech.foyang.pisca.feature.bacs.hourText
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.feeding_cancel
import tech.foyang.pisca.feature.bacs.resources.feeding_earlier
import tech.foyang.pisca.feature.bacs.resources.feeding_fill
import tech.foyang.pisca.feature.bacs.resources.feeding_fill_every
import tech.foyang.pisca.feature.bacs.resources.feeding_fill_first
import tech.foyang.pisca.feature.bacs.resources.feeding_fill_last
import tech.foyang.pisca.feature.bacs.resources.feeding_fill_result
import tech.foyang.pisca.feature.bacs.resources.feeding_later
import tech.foyang.pisca.feature.bacs.resources.feeding_ok
import tech.foyang.pisca.feature.bacs.resources.feeding_time_hour
import tech.foyang.pisca.feature.bacs.resources.feeding_time_minutes
import tech.foyang.pisca.feature.bacs.resources.feeding_time_range
import tech.foyang.pisca.feature.bacs.resources.feeding_time_taken
import tech.foyang.pisca.feature.bacs.resources.feeding_time_title
import kotlin.time.Duration.Companion.minutes

/** Une heure à la minute près, tapée au clavier. Sans [initial], les champs sont vides ; sans minutes, l'heure est ronde. */
@Composable
internal fun TimeDialog(
    initial: LocalTime?,
    taken: List<LocalTime>,
    onClose: () -> Unit,
    onPick: (LocalTime) -> Unit,
) {
    var hour by rememberSaveable { mutableStateOf(initial?.hour?.toLong()) }
    var minute by rememberSaveable { mutableStateOf(initial?.minute?.toLong()) }
    val time = typedTime(hour, minute)
    val error =
        when {
            hour == null -> null
            time == null -> stringResource(Res.string.feeding_time_range)
            time in taken -> stringResource(Res.string.feeding_time_taken)
            else -> null
        }
    Dialog(
        stringResource(Res.string.feeding_time_title),
        onClose,
        onConfirm = { time?.let(onPick) },
        enabled = time != null && error == null,
    ) {
        FieldPair(
            { share -> AmountField(hour, { hour = it }, stringResource(Res.string.feeding_time_hour), share) },
            { share -> AmountField(minute, { minute = it }, stringResource(Res.string.feeding_time_minutes), share) },
        )
        if (error != null) ErrorText(error)
    }
}

/** `null` tant que l'heure manque ou n'existe pas. */
private fun typedTime(
    hour: Long?,
    minute: Long?,
): LocalTime? {
    val minutes = minute ?: 0
    return hour?.takeIf { it < HOURS_PER_DAY && minutes < MINUTES_PER_HOUR }?.let { LocalTime(it.toInt(), minutes.toInt()) }
}

/** « De 7 h à 19 h, toutes les 4 h » : une première heure, un intervalle et une dernière heure remplissent la journée. */
@Composable
internal fun FillDialog(
    desk: FeedingDesk,
    onClose: () -> Unit,
    onFill: (List<LocalTime>) -> Unit,
) {
    val usual = desk.usualTimes
    val usualGap = usual.zipWithNext().firstOrNull()?.let { (a, b) -> b.minutes - a.minutes } ?: desk.minIntervalMinutes
    var first by rememberSaveable { mutableStateOf(usual.first().minutes) }
    var last by rememberSaveable { mutableStateOf(usual.last().minutes) }
    var gap by rememberSaveable { mutableStateOf(usualGap) }
    val times = desk.filled(timeOf(first), gap.minutes, timeOf(last))
    Dialog(stringResource(Res.string.feeding_fill), onClose, onConfirm = { onFill(times) }) {
        Stepper(stringResource(Res.string.feeding_fill_first), first, 0..last) { first = it }
        Stepper(stringResource(Res.string.feeding_fill_last), last, first..LAST_MINUTE) { last = it }
        Stepper(stringResource(Res.string.feeding_fill_every), gap, desk.minIntervalMinutes..LAST_MINUTE) { gap = it }
        Text(
            pluralStringResource(Res.plurals.feeding_fill_result, times.size, times.size, times.map { hourText(it) }.joinToString()),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun Dialog(
    title: String,
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
            ) { content() }
        },
        confirmButton = {
            TextButton({
                onConfirm()
                onClose()
            }, enabled = enabled) { Text(stringResource(Res.string.feeding_ok)) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(Res.string.feeding_cancel)) } },
    )
}

/** Des minutes par demi-heures, dans [range]. */
@Composable
private fun Stepper(
    label: String,
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
) {
    Column {
        QuietText(label)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Step(
                stringResource(Res.string.feeding_earlier, label),
                false,
                value > range.first,
            ) { onChange((value - HALF_HOUR).coerceIn(range)) }
            Text(
                hourText(timeOf(value)),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleLarge,
            )
            Step(
                stringResource(Res.string.feeding_later, label),
                true,
                value < range.last,
            ) { onChange((value + HALF_HOUR).coerceIn(range)) }
        }
    }
}

@Composable
private fun Step(
    spoken: String,
    up: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick,
        Modifier.size(PiscaLayout.touchTargetMin).semantics { contentDescription = spoken },
        enabled = enabled,
    ) { Icon(if (up) PiscaIcons.Add else PiscaIcons.Remove, contentDescription = null) }
}

private val LocalTime.minutes: Int get() = hour * MINUTES_PER_HOUR + minute

private fun timeOf(minutes: Int) = LocalTime(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)

private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val HALF_HOUR = 30

/** 23 h 30 : la dernière demi-heure du jour. */
private const val LAST_MINUTE = 1_410
