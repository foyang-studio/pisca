package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.ui.input.EntryField
import tech.foyang.pisca.core.ui.input.HalfUnitEntry
import tech.foyang.pisca.core.ui.input.KilogramField
import tech.foyang.pisca.core.ui.screen.LocalWindowFold
import tech.foyang.pisca.core.ui.screen.clearOfFold
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_box
import tech.foyang.pisca.feature.today.resources.today_cancel
import tech.foyang.pisca.feature.today.resources.today_close
import tech.foyang.pisca.feature.today.resources.today_earlier
import tech.foyang.pisca.feature.today.resources.today_how_much
import tech.foyang.pisca.feature.today.resources.today_kilograms
import tech.foyang.pisca.feature.today.resources.today_later_step
import tech.foyang.pisca.feature.today.resources.today_meal_title
import tech.foyang.pisca.feature.today.resources.today_quantity
import tech.foyang.pisca.feature.today.resources.today_save
import tech.foyang.pisca.feature.today.resources.today_undo
import tech.foyang.pisca.feature.today.resources.today_undo_detail
import tech.foyang.pisca.feature.today.resources.today_when
import tech.foyang.pisca.feature.today.resources.today_when_hint

/** Le détail du repas ouvert : « Nourri autrement » tant qu'il n'est pas noté, puis son appétit et de quoi le défaire. */
@Composable
internal fun OpenedMeal(
    day: FarmDay,
    entry: DayEntry,
    actions: DayActions,
) {
    val line = entry.opened?.let { day.line(it) } ?: return
    val fed = line.meal.fed
    key(line.key) {
        if (fed == null) FeedOtherwise(day, line, entry.quantity(day, line), actions) else GivenMeal(day, line, fed, actions)
    }
}

/** La quantité réelle, dans un champ prérempli (CA-21.2), et l'heure, celle du plan pour un repas noté après coup. */
@Composable
private fun FeedOtherwise(
    day: FarmDay,
    line: MealLine,
    offer: FeedQuantity?,
    actions: DayActions,
) {
    val started = offer as? FeedQuantity.Units
    val startUnit = if (offer == null) day.measure?.id?.value else started?.unitId
    var unitId by rememberSaveable { mutableStateOf(startUnit) }
    var amount by rememberSaveable { mutableStateOf((started?.halfUnits ?: (offer as? FeedQuantity.Grams)?.grams)?.takeIf { it > 0 }) }
    val proposed = if (line.moment == MealMoment.Unrecorded) line.meal.planned.time else day.readAt.time
    var minutes by rememberSaveable { mutableStateOf(proposed.hour * MINUTES_PER_HOUR + proposed.minute) }
    val now = day.readAt.hour * MINUTES_PER_HOUR + day.readAt.minute
    val quantity = amount?.takeIf { it > 0 }?.let { given -> unitId?.let { FeedQuantity.Units(given, it) } ?: FeedQuantity.Grams(given) }
    val time = LocalTime(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    AlertDialog(
        onDismissRequest = { actions.open(null) },
        modifier = Modifier.clearOfFold(),
        properties = DialogProperties(usePlatformDefaultWidth = LocalWindowFold.current == null),
        title = { Text(stringResource(Res.string.today_meal_title, hourText(line.meal.planned.time), line.tank.tank.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
                QuantityQuestion(day, unitId, amount, { amount = it }) {
                    unitId = it
                    amount = null
                }
                if (line.moment != MealMoment.Upcoming) TimeQuestion(time, minutes, now) { minutes = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { actions.feed(line.key, quantity, time.takeIf { line.says(minutes != now) }) },
                enabled = quantity != null,
            ) { Text(stringResource(Res.string.today_save)) }
        },
        dismissButton = { TextButton({ actions.open(null) }) { Text(stringResource(Res.string.today_cancel)) } },
    )
}

/**
 * L'heure affichée s'enregistre-t-elle telle quelle ? Un repas à donner laissé à « maintenant » garde l'heure exacte du geste. Un
 * repas noté après coup la dit toujours : sans elle, c'est l'heure prévue qui serait enregistrée.
 */
private fun MealLine.says(changed: Boolean): Boolean = moment == MealMoment.Unrecorded || (moment == MealMoment.Due && changed)

@Composable
private fun QuantityQuestion(
    day: FarmDay,
    unitId: String?,
    amount: Long?,
    onAmount: (Long?) -> Unit,
    onUnit: (String?) -> Unit,
) {
    val units = day.units.filter { it.inUse || it.id.value == unitId }
    Column {
        Text(stringResource(Res.string.today_how_much), style = MaterialTheme.typography.titleMedium)
        if (units.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
                units.forEach { unit -> FilterChip(unitId == unit.id.value, { onUnit(unit.id.value) }, { Text(unitName(unit)) }) }
                FilterChip(unitId == null, { onUnit(null) }, { Text(stringResource(Res.string.today_kilograms)) })
            }
        }
        key(unitId) {
            val label = stringResource(Res.string.today_quantity)
            val unit = units.find { it.id.value == unitId }
            if (unit == null) {
                KilogramField(amount, onAmount, label, Modifier.fillMaxWidth(), unit = rememberWeightNotation().kilogramSymbol)
            } else {
                EntryField(amount, onAmount, label, HalfUnitEntry, Modifier.fillMaxWidth(), unit = unitName(unit))
            }
        }
    }
}

@Composable
private fun unitName(unit: FeedingUnit): String = unit.name ?: stringResource(Res.string.today_box)

/** L'heure, par quarts d'heure, sans jamais dépasser maintenant. */
@Composable
private fun TimeQuestion(
    time: LocalTime,
    minutes: Int,
    now: Int,
    onChange: (Int) -> Unit,
) {
    Column {
        Text(stringResource(Res.string.today_when), style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            StepButton(
                PiscaIcons.Remove,
                stringResource(Res.string.today_earlier),
                minutes > 0,
            ) { onChange((minutes - QUARTER).coerceAtLeast(0)) }
            Text(
                hourText(time),
                style = MaterialTheme.typography.titleLarge,
                modifier =
                    Modifier.semantics {
                        liveRegion =
                            LiveRegionMode.Polite
                    },
            )
            StepButton(
                PiscaIcons.Add,
                stringResource(Res.string.today_later_step),
                minutes < now,
            ) { onChange((minutes + QUARTER).coerceAtMost(now)) }
        }
        Text(
            stringResource(Res.string.today_when_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StepButton(
    icon: ImageVector,
    spoken: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(PiscaLayout.touchTargetMin).semantics { contentDescription = spoken },
    ) { Icon(icon, contentDescription = null) }
}

/** Un repas noté : son appétit se corrige, et il se défait par une écriture inverse (CA-21.3). */
@Composable
private fun GivenMeal(
    day: FarmDay,
    line: MealLine,
    fed: HusbandryEvent,
    actions: DayActions,
) {
    AlertDialog(
        onDismissRequest = { actions.open(null) },
        modifier = Modifier.clearOfFold(),
        properties = DialogProperties(usePlatformDefaultWidth = LocalWindowFold.current == null),
        title = { Text(stringResource(Res.string.today_meal_title, hourText(line.meal.planned.time), line.tank.tank.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
                Text(day.givenText(line, fed), style = MaterialTheme.typography.bodyLarge)
                AppetiteQuestion(line, actions)
                Column {
                    OutlinedButton({ actions.undo(line.key) }, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin)) {
                        Text(stringResource(Res.string.today_undo), textAlign = TextAlign.Center)
                    }
                    Text(
                        stringResource(Res.string.today_undo_detail),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = { TextButton({ actions.open(null) }) { Text(stringResource(Res.string.today_close)) } },
    )
}

private const val MINUTES_PER_HOUR = 60
private const val QUARTER = 15
