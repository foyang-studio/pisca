package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.FieldPair
import tech.foyang.pisca.core.ui.form.Question
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.input.AmountField
import tech.foyang.pisca.core.ui.input.KilogramField
import tech.foyang.pisca.core.ui.money.rememberMoneyNotation
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_bag_price
import tech.foyang.pisca.feature.stocking.resources.stocking_bags
import tech.foyang.pisca.feature.stocking.resources.stocking_bought
import tech.foyang.pisca.feature.stocking.resources.stocking_bought_price
import tech.foyang.pisca.feature.stocking.resources.stocking_bought_weight
import tech.foyang.pisca.feature.stocking.resources.stocking_bought_weight_hint
import tech.foyang.pisca.feature.stocking.resources.stocking_deaths
import tech.foyang.pisca.feature.stocking.resources.stocking_gone
import tech.foyang.pisca.feature.stocking.resources.stocking_more
import tech.foyang.pisca.feature.stocking.resources.stocking_more_close
import tech.foyang.pisca.feature.stocking.resources.stocking_more_detail
import tech.foyang.pisca.feature.stocking.resources.stocking_more_edit
import tech.foyang.pisca.feature.stocking.resources.stocking_more_open
import tech.foyang.pisca.feature.stocking.resources.stocking_other_spending
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_bags
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_sale
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_zero
import tech.foyang.pisca.feature.stocking.resources.stocking_sold
import tech.foyang.pisca.feature.stocking.resources.stocking_sold_hint
import tech.foyang.pisca.feature.stocking.resources.stocking_sold_total
import tech.foyang.pisca.feature.stocking.resources.stocking_sold_weight
import tech.foyang.pisca.feature.stocking.resources.stocking_spent
import kotlin.math.roundToLong

/** Ce qui précise les calculs sans être demandé : replié au départ, et déplié s'il faut y corriger quelque chose. */
@Composable
internal fun KnownFacts(
    state: StockingUiState,
    desk: StockingDesk,
    edit: Edit,
) {
    var opened by rememberSaveable { mutableStateOf(false) }
    val expanded = opened || state.problems.any { it.isInFacts(state.entry) }
    val known = knownFacts(state.entry, desk.currency)
    val closedLabel = if (known.isEmpty()) Res.string.stocking_more_open else Res.string.stocking_more_edit
    Question(stringResource(Res.string.stocking_more)) {
        QuietText(stringResource(Res.string.stocking_more_detail))
        OutlinedButton(
            onClick = { opened = !expanded },
            modifier =
                Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin).semantics {
                    // TalkBack dit « réduit » ou « développé ».
                    if (expanded) {
                        collapse {
                            opened = false
                            true
                        }
                    } else {
                        expand {
                            opened = true
                            true
                        }
                    }
                },
        ) { Text(stringResource(if (expanded) Res.string.stocking_more_close else closedLabel)) }
        if (!expanded && known.isNotEmpty()) QuietText(known.joinToString(" · "))
    }
    if (expanded) {
        BoughtFacts(state, desk, edit)
        if (state.entry.underWay) {
            GoneFacts(state, desk, edit)
            SpentFacts(state, desk, edit)
        }
    }
}

@Composable
private fun BoughtFacts(
    state: StockingUiState,
    desk: StockingDesk,
    edit: Edit,
) {
    val entry = state.entry
    val usual =
        desk.species
            ?.stockingWeightG
            ?.value
            ?.roundToLong()
    Question(stringResource(Res.string.stocking_bought)) {
        if (entry.underWay && entry.headcount != Headcount.FromStart) StartCountField(entry, state.problems, edit)
        FieldPair(
            first = { modifier ->
                AmountField(
                    value = entry.stockedWeightG,
                    onValueChange = { grams -> edit { it.copy(stockedWeightG = grams) } },
                    label = stringResource(Res.string.stocking_bought_weight),
                    modifier = modifier,
                    unit = rememberWeightNotation().gramSymbol,
                    hint = usual?.let { stringResource(Res.string.stocking_bought_weight_hint, formattedWeight(it)) },
                    error = state.problems.text(StockingProblem.StockedWeightZero, Res.string.stocking_problem_zero),
                )
            },
            second = { modifier ->
                AmountField(
                    value = entry.unitPrice,
                    onValueChange = { price -> edit { it.copy(unitPrice = price) } },
                    label = stringResource(Res.string.stocking_bought_price),
                    modifier = modifier,
                    unit = rememberMoneyNotation(desk.currency).symbol,
                )
            },
        )
        if (entry.underWay) TargetField(entry, state.problems, desk, edit)
    }
}

@Composable
private fun GoneFacts(
    state: StockingUiState,
    desk: StockingDesk,
    edit: Edit,
) {
    val entry = state.entry
    Question(stringResource(Res.string.stocking_gone)) {
        FieldPair(
            first = { modifier ->
                AmountField(entry.deaths, { n -> edit { it.copy(deaths = n) } }, stringResource(Res.string.stocking_deaths), modifier)
            },
            second = { modifier ->
                AmountField(entry.soldCount, { n -> edit { it.copy(soldCount = n) } }, stringResource(Res.string.stocking_sold), modifier)
            },
        )
        KilogramField(
            grams = entry.soldWeightG,
            onValueChange = { grams -> edit { it.copy(soldWeightG = grams) } },
            label = stringResource(Res.string.stocking_sold_weight),
            modifier = Modifier.fillMaxWidth(),
            unit = rememberWeightNotation().kilogramSymbol,
            hint = stringResource(Res.string.stocking_sold_hint),
        )
        AmountField(
            value = entry.soldTotal,
            onValueChange = { total -> edit { it.copy(soldTotal = total) } },
            label = stringResource(Res.string.stocking_sold_total),
            modifier = Modifier.fillMaxWidth(),
            unit = rememberMoneyNotation(desk.currency).symbol,
            error = state.problems.text(StockingProblem.SaleWithoutQuantity, Res.string.stocking_problem_sale),
        )
    }
}

@Composable
private fun SpentFacts(
    state: StockingUiState,
    desk: StockingDesk,
    edit: Edit,
) {
    val entry = state.entry
    val currency = rememberMoneyNotation(desk.currency).symbol
    Question(stringResource(Res.string.stocking_spent)) {
        FieldPair(
            first = { modifier ->
                AmountField(entry.feedBags, { n -> edit { it.copy(feedBags = n) } }, stringResource(Res.string.stocking_bags), modifier)
            },
            second = { modifier ->
                AmountField(
                    value = entry.bagPrice,
                    onValueChange = { price -> edit { it.copy(bagPrice = price) } },
                    label = stringResource(Res.string.stocking_bag_price),
                    modifier = modifier,
                    unit = currency,
                )
            },
        )
        state.problems.text(StockingProblem.BagsIncomplete, Res.string.stocking_problem_bags)?.let { ErrorText(it) }
        AmountField(
            value = entry.otherSpending,
            onValueChange = { total -> edit { it.copy(otherSpending = total) } },
            label = stringResource(Res.string.stocking_other_spending),
            modifier = Modifier.fillMaxWidth(),
            unit = currency,
        )
    }
}

/** Vrai si ce qu'il faut corriger est dans la partie repliée. */
private fun StockingProblem.isInFacts(entry: StockingEntry): Boolean =
    when (this) {
        StockingProblem.StockedWeightZero, StockingProblem.SaleWithoutQuantity, StockingProblem.BagsIncomplete,
        StockingProblem.MoreGoneThanStocked,
        -> true

        StockingProblem.StartCountZero -> entry.underWay && entry.headcount != Headcount.FromStart

        StockingProblem.TargetWeightZero -> entry.underWay

        StockingProblem.DateMissing, StockingProblem.DateInFuture, StockingProblem.StartCountMissing, StockingProblem.RangeIncomplete,
        StockingProblem.RangeReversed, StockingProblem.MeanWeightZero,
        -> false
    }
