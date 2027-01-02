package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem
import tech.foyang.pisca.core.ui.form.AnswerRow
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.FieldPair
import tech.foyang.pisca.core.ui.form.Question
import tech.foyang.pisca.core.ui.input.AmountField
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_count
import tech.foyang.pisca.feature.stocking.resources.stocking_count_hint
import tech.foyang.pisca.feature.stocking.resources.stocking_count_new
import tech.foyang.pisca.feature.stocking.resources.stocking_left
import tech.foyang.pisca.feature.stocking.resources.stocking_left_high
import tech.foyang.pisca.feature.stocking.resources.stocking_left_low
import tech.foyang.pisca.feature.stocking.resources.stocking_left_range
import tech.foyang.pisca.feature.stocking.resources.stocking_left_range_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_left_start
import tech.foyang.pisca.feature.stocking.resources.stocking_left_start_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_left_unknown
import tech.foyang.pisca.feature.stocking.resources.stocking_left_unknown_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_mean
import tech.foyang.pisca.feature.stocking.resources.stocking_mean_hint
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_range
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_range_reversed
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_start_missing
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_zero
import tech.foyang.pisca.feature.stocking.resources.stocking_start
import tech.foyang.pisca.feature.stocking.resources.stocking_start_now
import tech.foyang.pisca.feature.stocking.resources.stocking_start_now_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_start_under_way
import tech.foyang.pisca.feature.stocking.resources.stocking_start_under_way_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_started_with
import tech.foyang.pisca.feature.stocking.resources.stocking_target
import tech.foyang.pisca.feature.stocking.resources.stocking_target_hint
import kotlin.math.roundToLong

/** Change une réponse, à partir de la saisie la plus récente. */
internal typealias Edit = ((StockingEntry) -> StockingEntry) -> Unit

/** Les questions, dans l'ordre où l'éleveur y pense ; ce qui est facultatif vient après. */
@Composable
internal fun StockingQuestions(
    state: StockingUiState,
    desk: StockingDesk,
    edit: Edit,
) {
    val entry = state.entry
    StartQuestion(entry.underWay) { underWay ->
        // La date proposée suit la réponse, tant que l'éleveur n'en a pas choisi une autre.
        edit { current ->
            val untouched = current.stockedOn == null || current.stockedOn == desk.today
            current.copy(underWay = underWay, stockedOn = if (untouched) desk.today.takeUnless { underWay } else current.stockedOn)
        }
    }
    DateQuestion(entry.stockedOn, desk.today, state.preview.day, state.problems) { date -> edit { it.copy(stockedOn = date) } }
    if (entry.underWay) {
        LeftQuestion(entry, state.problems, edit)
        AmountField(
            value = entry.meanWeightG,
            onValueChange = { grams -> edit { it.copy(meanWeightG = grams) } },
            label = stringResource(Res.string.stocking_mean),
            modifier = Modifier.fillMaxWidth(),
            unit = rememberWeightNotation().gramSymbol,
            hint = desk.species?.let { stringResource(Res.string.stocking_mean_hint) },
            error = state.problems.text(StockingProblem.MeanWeightZero, Res.string.stocking_problem_zero),
        )
    } else {
        NewQuestion(entry, state.problems, desk, edit)
    }
    KnownFacts(state, desk, edit)
}

@Composable
private fun StartQuestion(
    underWay: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Question(stringResource(Res.string.stocking_start), Modifier.selectableGroup()) {
        AnswerRow(
            title = stringResource(Res.string.stocking_start_now),
            detail = stringResource(Res.string.stocking_start_now_detail),
            selected = !underWay,
            onSelect = { onChange(false) },
        )
        AnswerRow(
            title = stringResource(Res.string.stocking_start_under_way),
            detail = stringResource(Res.string.stocking_start_under_way_detail),
            selected = underWay,
            onSelect = { onChange(true) },
        )
    }
}

@Composable
private fun NewQuestion(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    desk: StockingDesk,
    edit: Edit,
) {
    Question(stringResource(Res.string.stocking_count_new)) {
        AmountField(
            value = entry.stockedCount,
            onValueChange = { count -> edit { it.copy(stockedCount = count) } },
            label = stringResource(Res.string.stocking_count),
            modifier = Modifier.fillMaxWidth(),
            hint = stringResource(Res.string.stocking_count_hint),
            error = problems.text(StockingProblem.StartCountZero, Res.string.stocking_problem_zero),
        )
        TargetField(entry, problems, desk, edit)
    }
}

@Composable
internal fun TargetField(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    desk: StockingDesk,
    edit: Edit,
) {
    val usual =
        desk.species
            ?.parameters
            ?.twin
            ?.targetWeightG
            ?.value
            ?.roundToLong()
    AmountField(
        value = entry.targetWeightG,
        onValueChange = { grams -> edit { it.copy(targetWeightG = grams) } },
        label = stringResource(Res.string.stocking_target),
        modifier = Modifier.fillMaxWidth(),
        unit = rememberWeightNotation().gramSymbol,
        hint = usual?.let { stringResource(Res.string.stocking_target_hint, formattedWeight(it)) },
        error = problems.text(StockingProblem.TargetWeightZero, Res.string.stocking_problem_zero),
    )
}

@Composable
private fun LeftQuestion(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    edit: Edit,
) {
    Question(stringResource(Res.string.stocking_left), Modifier.selectableGroup()) {
        val select = { headcount: Headcount -> edit { it.copy(headcount = headcount) } }
        AnswerRow(
            title = stringResource(Res.string.stocking_left_range),
            detail = stringResource(Res.string.stocking_left_range_detail),
            selected = entry.headcount == Headcount.Approximate,
            onSelect = { select(Headcount.Approximate) },
        )
        if (entry.headcount == Headcount.Approximate) RangeFields(entry, problems, edit)
        AnswerRow(
            title = stringResource(Res.string.stocking_left_start),
            detail = stringResource(Res.string.stocking_left_start_detail),
            selected = entry.headcount == Headcount.FromStart,
            onSelect = { select(Headcount.FromStart) },
        )
        if (entry.headcount == Headcount.FromStart) StartCountField(entry, problems, edit)
        AnswerRow(
            title = stringResource(Res.string.stocking_left_unknown),
            detail = stringResource(Res.string.stocking_left_unknown_detail),
            selected = entry.headcount == Headcount.Unknown,
            onSelect = { select(Headcount.Unknown) },
        )
    }
}

@Composable
private fun RangeFields(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    edit: Edit,
) {
    FieldPair(
        first = { modifier ->
            AmountField(entry.low, { low -> edit { it.copy(low = low) } }, stringResource(Res.string.stocking_left_low), modifier)
        },
        second = { modifier ->
            AmountField(entry.high, { high -> edit { it.copy(high = high) } }, stringResource(Res.string.stocking_left_high), modifier)
        },
    )
    problems.text(StockingProblem.RangeIncomplete, Res.string.stocking_problem_range)?.let { ErrorText(it) }
    problems.text(StockingProblem.RangeReversed, Res.string.stocking_problem_range_reversed)?.let { ErrorText(it) }
}

@Composable
internal fun StartCountField(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    edit: Edit,
) {
    AmountField(
        value = entry.stockedCount,
        onValueChange = { count -> edit { it.copy(stockedCount = count) } },
        label = stringResource(Res.string.stocking_started_with),
        modifier = Modifier.fillMaxWidth(),
        error =
            problems.text(StockingProblem.StartCountMissing, Res.string.stocking_problem_start_missing)
                ?: problems.text(StockingProblem.StartCountZero, Res.string.stocking_problem_zero),
    )
}

/** Le message [text] si [problem] est à corriger. */
@Composable
internal fun List<StockingProblem>.text(
    problem: StockingProblem,
    text: StringResource,
): String? = if (problem in this) stringResource(text) else null
