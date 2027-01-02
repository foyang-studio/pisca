package tech.foyang.pisca.feature.bacs.feeding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.domain.feeding.MealEntry
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.form.AnswerRow
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.Question
import tech.foyang.pisca.core.ui.input.EntryField
import tech.foyang.pisca.core.ui.input.HalfUnitEntry
import tech.foyang.pisca.core.ui.input.KilogramEntry
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import tech.foyang.pisca.feature.bacs.hourText
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.feeding_evenly
import tech.foyang.pisca.feature.bacs.resources.feeding_fill
import tech.foyang.pisca.feature.bacs.resources.feeding_quantity
import tech.foyang.pisca.feature.bacs.resources.feeding_quantity_missing
import tech.foyang.pisca.feature.bacs.resources.feeding_time_add
import tech.foyang.pisca.feature.bacs.resources.feeding_time_change
import tech.foyang.pisca.feature.bacs.resources.feeding_time_remove
import tech.foyang.pisca.feature.bacs.resources.feeding_times
import tech.foyang.pisca.feature.bacs.resources.feeding_times_auto
import tech.foyang.pisca.feature.bacs.resources.feeding_times_auto_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_times_none
import tech.foyang.pisca.feature.bacs.resources.feeding_times_own
import tech.foyang.pisca.feature.bacs.resources.feeding_times_own_detail

/** Les repas de la journée : leurs heures et, avec « Mes quantités », ce que chacun reçoit (CA-29.2). */
@Composable
internal fun TimesQuestion(
    state: FeedingUiState,
    desk: FeedingDesk,
    actions: FeedingActions,
) {
    val entry = state.entry
    val free = entry.mode == FeedingMode.Calculated || entry.mode == FeedingMode.OwnPercent
    Question(stringResource(Res.string.feeding_times)) {
        if (free) {
            AnswerRow(
                stringResource(Res.string.feeding_times_auto),
                stringResource(Res.string.feeding_times_auto_detail),
                entry.meals.isEmpty(),
            ) {
                actions.edit { it.withTimes(emptyList()) }
            }
            AnswerRow(
                stringResource(Res.string.feeding_times_own),
                stringResource(Res.string.feeding_times_own_detail),
                entry.meals.isNotEmpty(),
            ) {
                actions.edit { if (it.meals.isEmpty()) desk.withOwnTimes(it) else it }
            }
            if (entry.meals.isEmpty()) return@Question
        }
        entry.meals.forEach { meal -> key(meal.time) { MealRow(meal, state, desk, actions) } }
        if (FeedingProblem.NoMeal in state.problems) ErrorText(stringResource(Res.string.feeding_times_none))
        if (FeedingProblem.QuantityMissing in state.problems) ErrorText(stringResource(Res.string.feeding_quantity_missing))
        if (entry.canRepeat) ActionButton(stringResource(Res.string.feeding_evenly)) { actions.edit { it.evenly() } }
        AddAndFill(entry, desk, actions)
    }
}

/** Une quantité dite, et d'autres repas qui attendent la leur. */
private val FeedingEntry.canRepeat: Boolean
    get() = mode == FeedingMode.OwnQuantities && meals.any { it.amount != null } && meals.any { it.amount == null }

@Composable
private fun AddAndFill(
    entry: FeedingEntry,
    desk: FeedingDesk,
    actions: FeedingActions,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var filling by rememberSaveable { mutableStateOf(false) }
    ActionButton(stringResource(Res.string.feeding_time_add)) { adding = true }
    ActionButton(stringResource(Res.string.feeding_fill)) { filling = true }
    if (adding) {
        TimeDialog(null, entry.meals.map { it.time }, { adding = false }) { time ->
            actions.edit { it.withTime(null, time) }
        }
    }
    if (filling) FillDialog(desk, entry.meals.map { it.time }, { filling = false }) { times -> actions.edit { it.withTimes(times) } }
}

@Composable
private fun ActionButton(
    label: String,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin)) { Text(label) }
}

@Composable
private fun MealRow(
    meal: MealEntry,
    state: FeedingUiState,
    desk: FeedingDesk,
    actions: FeedingActions,
) {
    var changing by rememberSaveable { mutableStateOf(false) }
    val hour = hourText(meal.time)
    val change = stringResource(Res.string.feeding_time_change, hour)
    val remove = stringResource(Res.string.feeding_time_remove, hour)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        val quantities = state.entry.mode == FeedingMode.OwnQuantities && !PiscaTheme.enlarged
        OutlinedButton(
            { changing = true },
            Modifier.heightIn(min = PiscaLayout.touchTargetMin).semantics { contentDescription = change },
        ) { Text(hour, style = MaterialTheme.typography.titleMedium) }
        if (quantities) Quantity(meal, state, desk, actions, Modifier.weight(1f)) else Column(Modifier.weight(1f)) {}
        IconButton(
            { actions.edit { it.without(meal.time) } },
            Modifier.size(PiscaLayout.touchTargetMin).semantics { contentDescription = remove },
        ) { Icon(PiscaIcons.Close, contentDescription = null) }
    }
    if (state.entry.mode == FeedingMode.OwnQuantities && PiscaTheme.enlarged) Quantity(meal, state, desk, actions, Modifier.fillMaxWidth())
    if (changing) {
        TimeDialog(meal.time, state.entry.meals.map { it.time } - meal.time, { changing = false }) { time ->
            actions.edit { it.withTime(meal.time, time) }
        }
    }
}

@Composable
private fun Quantity(
    meal: MealEntry,
    state: FeedingUiState,
    desk: FeedingDesk,
    actions: FeedingActions,
    modifier: Modifier,
) {
    val unit = desk.units.find { it.id.value == state.entry.unitId }
    key(state.entry.unitId) {
        EntryField(
            meal.amount,
            { amount -> actions.edit { it.withAmount(meal.time, amount) } },
            stringResource(Res.string.feeding_quantity),
            if (unit == null) KilogramEntry else HalfUnitEntry,
            modifier,
            unit = if (unit == null) rememberWeightNotation().kilogramSymbol else unitName(unit),
        )
    }
}
