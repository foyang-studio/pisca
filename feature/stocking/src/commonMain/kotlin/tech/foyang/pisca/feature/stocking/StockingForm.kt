package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem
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
    spots: Spots,
) {
    val entry = state.entry
    StartQuestion(entry.underWay) { underWay ->
        // La date proposée suit la réponse, tant que l'éleveur n'en a pas choisi une autre.
        edit { current ->
            val untouched = current.stockedOn == null || current.stockedOn == desk.today
            current.copy(underWay = underWay, stockedOn = if (untouched) desk.today.takeUnless { underWay } else current.stockedOn)
        }
    }
    DateQuestion(entry.stockedOn, desk.today, state.preview.day, state.problems, spots.mark(Spot.Date)) { date ->
        edit { it.copy(stockedOn = date) }
    }
    if (entry.underWay) {
        LeftQuestion(entry, state.problems, edit, spots.mark(Spot.Count))
        AmountField(
            value = entry.meanWeightG,
            onValueChange = { grams -> edit { it.copy(meanWeightG = grams) } },
            label = stringResource(Res.string.stocking_mean),
            modifier = spots.mark(Spot.Weight).fillMaxWidth(),
            unit = rememberWeightNotation().gramSymbol,
            hint = desk.species?.let { stringResource(Res.string.stocking_mean_hint) },
            error = state.problems.text(StockingProblem.MeanWeightZero, Res.string.stocking_problem_zero),
        )
    } else {
        NewQuestion(entry, state.problems, edit, spots.mark(Spot.Count))
    }
    KnownFacts(state, desk, edit, spots)
}

@Composable
private fun StartQuestion(
    underWay: Boolean,
    onChange: (Boolean) -> Unit,
) {
    ChoiceQuestion(
        stringResource(Res.string.stocking_start),
        listOf(
            Choice(
                title = stringResource(Res.string.stocking_start_now),
                detail = stringResource(Res.string.stocking_start_now_detail),
                selected = !underWay,
                onSelect = { onChange(false) },
            ),
            Choice(
                title = stringResource(Res.string.stocking_start_under_way),
                detail = stringResource(Res.string.stocking_start_under_way_detail),
                selected = underWay,
                onSelect = { onChange(true) },
            ),
        ),
    )
}

@Composable
private fun NewQuestion(
    entry: StockingEntry,
    problems: List<StockingProblem>,
    edit: Edit,
    modifier: Modifier = Modifier,
) {
    Question(stringResource(Res.string.stocking_count_new), modifier) {
        AmountField(
            value = entry.stockedCount,
            onValueChange = { count -> edit { it.copy(stockedCount = count) } },
            label = stringResource(Res.string.stocking_count),
            modifier = Modifier.fillMaxWidth(),
            hint = stringResource(Res.string.stocking_count_hint),
            error = problems.text(StockingProblem.StartCountZero, Res.string.stocking_problem_zero),
        )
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
    modifier: Modifier = Modifier,
) {
    val choice = @Composable { headcount: Headcount, title: StringResource, detail: StringResource ->
        Choice(stringResource(title), stringResource(detail), entry.headcount == headcount) { edit { it.copy(headcount = headcount) } }
    }
    ChoiceQuestion(
        stringResource(Res.string.stocking_left),
        listOf(
            choice(Headcount.Approximate, Res.string.stocking_left_range, Res.string.stocking_left_range_detail),
            choice(Headcount.Unknown, Res.string.stocking_left_unknown, Res.string.stocking_left_unknown_detail),
            choice(Headcount.FromStart, Res.string.stocking_left_start, Res.string.stocking_left_start_detail),
        ),
        modifier,
    ) {
        when (entry.headcount) {
            Headcount.Approximate -> RangeFields(entry, problems, edit)
            Headcount.FromStart -> StartCountField(entry, problems, edit)
            Headcount.Unknown -> Unit
        }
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
