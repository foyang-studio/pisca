package tech.foyang.pisca.feature.bacs.feeding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.AdviceQuestion
import tech.foyang.pisca.core.domain.engine.meal.AdviceStep
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.form.AnswerRow
import tech.foyang.pisca.core.ui.form.BigButton
import tech.foyang.pisca.core.ui.form.Question
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.input.EntryField
import tech.foyang.pisca.core.ui.input.PercentEntry
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_calculated
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_own_quantities
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_satiety
import tech.foyang.pisca.feature.bacs.resources.feeding_accept
import tech.foyang.pisca.feature.bacs.resources.feeding_advice
import tech.foyang.pisca.feature.bacs.resources.feeding_ask_number
import tech.foyang.pisca.feature.bacs.resources.feeding_ask_same
import tech.foyang.pisca.feature.bacs.resources.feeding_ask_watch
import tech.foyang.pisca.feature.bacs.resources.feeding_because_none
import tech.foyang.pisca.feature.bacs.resources.feeding_because_number
import tech.foyang.pisca.feature.bacs.resources.feeding_because_same
import tech.foyang.pisca.feature.bacs.resources.feeding_because_watch
import tech.foyang.pisca.feature.bacs.resources.feeding_box
import tech.foyang.pisca.feature.bacs.resources.feeding_calculated_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_economy
import tech.foyang.pisca.feature.bacs.resources.feeding_economy_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_kilograms
import tech.foyang.pisca.feature.bacs.resources.feeding_method
import tech.foyang.pisca.feature.bacs.resources.feeding_no
import tech.foyang.pisca.feature.bacs.resources.feeding_own_percent
import tech.foyang.pisca.feature.bacs.resources.feeding_own_percent_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_own_quantities_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_percent
import tech.foyang.pisca.feature.bacs.resources.feeding_percent_missing
import tech.foyang.pisca.feature.bacs.resources.feeding_percent_range
import tech.foyang.pisca.feature.bacs.resources.feeding_restart
import tech.foyang.pisca.feature.bacs.resources.feeding_satiety_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_table
import tech.foyang.pisca.feature.bacs.resources.feeding_table_blended
import tech.foyang.pisca.feature.bacs.resources.feeding_table_blended_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_table_field
import tech.foyang.pisca.feature.bacs.resources.feeding_table_field_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_table_unset
import tech.foyang.pisca.feature.bacs.resources.feeding_unit
import tech.foyang.pisca.feature.bacs.resources.feeding_unknown
import tech.foyang.pisca.feature.bacs.resources.feeding_unknown_detail
import tech.foyang.pisca.feature.bacs.resources.feeding_yes

/** Les quatre méthodes, et « Je ne sais pas », qui est une réponse (CA-29.4). */
@Composable
internal fun MethodQuestion(
    state: FeedingUiState,
    actions: FeedingActions,
) {
    Question(stringResource(Res.string.feeding_method)) {
        FeedingMode.entries.forEach { mode ->
            val selected = state.answers == null && state.entry.mode == mode
            AnswerRow(methodName(mode), stringResource(mode.detail), selected) { actions.choose(mode) }
        }
        AnswerRow(stringResource(Res.string.feeding_unknown), stringResource(Res.string.feeding_unknown_detail), state.answers != null) {
            if (state.answers == null) actions.ask(emptyList())
        }
    }
}

@Composable
private fun methodName(mode: FeedingMode): String =
    stringResource(
        when (mode) {
            FeedingMode.Satiety -> Res.string.bacs_meals_satiety
            FeedingMode.Calculated -> Res.string.bacs_meals_calculated
            FeedingMode.OwnPercent -> Res.string.feeding_own_percent
            FeedingMode.OwnQuantities -> Res.string.bacs_meals_own_quantities
        },
    )

private val FeedingMode.detail: StringResource
    get() =
        when (this) {
            FeedingMode.Satiety -> Res.string.feeding_satiety_detail
            FeedingMode.Calculated -> Res.string.feeding_calculated_detail
            FeedingMode.OwnPercent -> Res.string.feeding_own_percent_detail
            FeedingMode.OwnQuantities -> Res.string.feeding_own_quantities_detail
        }

/** Une question à la fois, puis une méthode et pourquoi ; l'éleveur la prend, ou en choisit une autre au-dessus. */
@Composable
internal fun Advice(
    step: AdviceStep,
    answers: List<Boolean>,
    actions: FeedingActions,
) {
    Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(
            Modifier.padding(PiscaSpacing.space4).semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
        ) {
            when (step) {
                is AdviceStep.Ask -> {
                    CardTitle(stringResource(step.question.text))
                    BigButton(stringResource(Res.string.feeding_yes), { actions.ask(answers + true) })
                    BigButton(stringResource(Res.string.feeding_no), { actions.ask(answers + false) })
                }

                is AdviceStep.Propose -> {
                    CardTitle(stringResource(Res.string.feeding_advice, methodName(step.method)))
                    QuietText(stringResource(because(step.because)))
                    BigButton(stringResource(Res.string.feeding_accept), { actions.choose(step.method) })
                    TextButton({ actions.ask(emptyList()) }, Modifier.heightIn(min = PiscaLayout.touchTargetMin)) {
                        Text(stringResource(Res.string.feeding_restart))
                    }
                }
            }
        }
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
}

private val AdviceQuestion.text: StringResource
    get() =
        when (this) {
            AdviceQuestion.WatchesThemEat -> Res.string.feeding_ask_watch
            AdviceQuestion.KnowsTheirNumber -> Res.string.feeding_ask_number
            AdviceQuestion.GivesTheSameQuantity -> Res.string.feeding_ask_same
        }

private fun because(question: AdviceQuestion?): StringResource =
    when (question) {
        AdviceQuestion.WatchesThemEat -> Res.string.feeding_because_watch
        AdviceQuestion.KnowsTheirNumber -> Res.string.feeding_because_number
        AdviceQuestion.GivesTheSameQuantity -> Res.string.feeding_because_same
        null -> Res.string.feeding_because_none
    }

/** « Ration calculée » : le rythme, puis la table. */
@Composable
internal fun CalculatedQuestions(
    entry: FeedingEntry,
    actions: FeedingActions,
) {
    val economy = entry.pace == FeedingPace.Economy
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = PiscaLayout.touchTargetMin)
            .toggleable(economy, role = Role.Switch) { on ->
                actions.edit { it.copy(pace = if (on) FeedingPace.Economy else FeedingPace.Normal) }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.feeding_economy), style = MaterialTheme.typography.bodyLarge)
            QuietText(stringResource(Res.string.feeding_economy_detail))
        }
        Switch(economy, onCheckedChange = null)
    }
    Question(stringResource(Res.string.feeding_table)) {
        val blended = (entry.table ?: RationTable.Proposed) == RationTable.Blended
        if (entry.table == null) QuietText(stringResource(Res.string.feeding_table_unset))
        AnswerRow(stringResource(Res.string.feeding_table_field), stringResource(Res.string.feeding_table_field_detail), !blended) {
            actions.edit { it.copy(table = RationTable.Field) }
        }
        AnswerRow(stringResource(Res.string.feeding_table_blended), stringResource(Res.string.feeding_table_blended_detail), blended) {
            actions.edit { it.copy(table = RationTable.Blended) }
        }
    }
}

@Composable
internal fun PercentQuestion(
    state: FeedingUiState,
    actions: FeedingActions,
) {
    val error =
        when {
            FeedingProblem.PercentMissing in state.problems -> stringResource(Res.string.feeding_percent_missing)
            FeedingProblem.PercentOutOfRange in state.problems -> stringResource(Res.string.feeding_percent_range)
            else -> null
        }
    EntryField(
        state.entry.percentHundredths,
        { typed -> actions.edit { it.copy(percentHundredths = typed) } },
        stringResource(Res.string.feeding_percent),
        PercentEntry,
        Modifier.fillMaxWidth(),
        unit = PERCENT_SIGN,
        error = error,
    )
}

/** « Mes quantités » : l'unité d'abord, la même pour tous les repas. */
@Composable
internal fun UnitQuestion(
    entry: FeedingEntry,
    units: List<FeedingUnit>,
    actions: FeedingActions,
) {
    if (units.isEmpty()) return
    val tall = Modifier.heightIn(min = PiscaLayout.touchTargetMin)
    Question(stringResource(Res.string.feeding_unit)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            units.forEach { unit ->
                val id = unit.id.value
                FilterChip(entry.unitId == id, { actions.edit { it.withUnit(id) } }, { Text(unitName(unit)) }, tall)
            }
            FilterChip(
                entry.unitId == null,
                { actions.edit { it.withUnit(null) } },
                { Text(stringResource(Res.string.feeding_kilograms)) },
                tall,
            )
        }
    }
}

@Composable
internal fun unitName(unit: FeedingUnit): String = unit.name ?: stringResource(Res.string.feeding_box)

private const val PERCENT_SIGN = "%"
