package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.components.TaskRow
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.MealPlanSignal
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_all_given
import tech.foyang.pisca.feature.today.resources.today_appetite
import tech.foyang.pisca.feature.today.resources.today_counted_empty
import tech.foyang.pisca.feature.today.resources.today_given
import tech.foyang.pisca.feature.today.resources.today_later
import tech.foyang.pisca.feature.today.resources.today_meal_spoken
import tech.foyang.pisca.feature.today.resources.today_no_batch
import tech.foyang.pisca.feature.today.resources.today_now
import tech.foyang.pisca.feature.today.resources.today_proposed
import tech.foyang.pisca.feature.today.resources.today_reduced
import tech.foyang.pisca.feature.today.resources.today_refused_detail
import tech.foyang.pisca.feature.today.resources.today_refused_title
import tech.foyang.pisca.feature.today.resources.today_stock
import tech.foyang.pisca.feature.today.resources.today_stock_spoken
import tech.foyang.pisca.feature.today.resources.today_unknown_species
import tech.foyang.pisca.feature.today.resources.today_unrecorded
import tech.foyang.pisca.feature.today.resources.today_unrecorded_detail
import tech.foyang.pisca.feature.today.resources.today_with_weight

/** Les repas du jour : d'abord ce qui est à faire maintenant, puis ce qui reste à noter, ce qui est donné et ce qui vient. */
@Composable
internal fun DaySections(
    day: FarmDay,
    entry: DayEntry,
    actions: DayActions,
    onStock: (TankId) -> Unit,
) {
    val lines = day.lines()
    val byMoment = lines.groupBy { it.moment }
    RefusedCards(day)
    Section(Res.string.today_now.takeIf { MealMoment.Due in byMoment }) {
        byMoment[MealMoment.Due].orEmpty().forEach { DueMeal(day, it, entry, actions) }
    }
    if (lines.isNotEmpty() && lines.all { it.moment == MealMoment.Fed }) {
        Text(stringResource(Res.string.today_all_given), style = MaterialTheme.typography.titleMedium)
    }
    Section(Res.string.today_unrecorded.takeIf { MealMoment.Unrecorded in byMoment }) {
        byMoment[MealMoment.Unrecorded].orEmpty().forEach {
            WaitingMeal(day, it, stringResource(Res.string.today_unrecorded_detail), entry, actions)
        }
    }
    Section(Res.string.today_given.takeIf { MealMoment.Fed in byMoment }) {
        GivenMeals(day, byMoment[MealMoment.Fed].orEmpty(), actions)
    }
    Section(Res.string.today_later.takeIf { MealMoment.Upcoming in byMoment }) {
        byMoment[MealMoment.Upcoming].orEmpty().forEach { line ->
            val quantity = entry.quantity(day, line)?.takeIf { !it.isZero }
            WaitingMeal(day, line, if (quantity == null) day.basisText(line) else day.quantityText(line, quantity), entry, actions)
        }
    }
    TanksWithoutMeals(day.tanks, onStock)
    Notes(day)
}

/** Une partie de la journée ; sans [title], rien. */
@Composable
private fun Section(
    title: StringResource?,
    content: @Composable () -> Unit,
) {
    if (title == null) return
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

/** Le dernier repas donné à chaque bac attend son appétit, en un geste ; les plus anciens se rouvrent d'un appui. */
@Composable
private fun GivenMeals(
    day: FarmDay,
    lines: List<MealLine>,
    actions: DayActions,
) {
    val latest = lines.groupBy { it.key.tankId }.map { (_, meals) -> meals.maxBy { it.meal.slot.rank }.key }
    lines.forEach { line ->
        val fed = line.meal.fed ?: return@forEach
        val given = day.givenText(line, fed)
        val appetite = line.meal.appetite?.let { appetiteText(it) }
        val detail = if (appetite == null) given else stringResource(Res.string.today_with_weight, given, appetite)
        TaskRow(
            time = hourText(line.meal.planned.time),
            title = line.tank.tank.name,
            detail = detail,
            state = TaskState.PastDone,
            spokenText = stringResource(Res.string.today_meal_spoken, hourSpoken(line.meal.planned.time), line.tank.tank.name, detail),
            onClick = { actions.open(line.key) },
        )
        if (appetite == null && line.key in latest) AppetiteQuestion(line, actions)
    }
}

/** Trois réponses, un geste (CA-22.1). */
@Composable
internal fun AppetiteQuestion(
    line: MealLine,
    actions: DayActions,
) {
    Column {
        Text(
            stringResource(Res.string.today_appetite),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            Appetite.entries.forEach { appetite ->
                FilterChip(line.meal.appetite == appetite, { actions.note(line.key, appetite) }, { Text(appetiteText(appetite)) })
            }
        }
    }
}

/** Un refus noté aujourd'hui : l'eau ou la santé sont à regarder (CA-22.3). */
@Composable
private fun RefusedCards(day: FarmDay) {
    day.tanks.filterIsInstance<TankDay.Stocked>().filter { MealPlanSignal.RefusedToday in it.plan.plan.signals }.forEach { tank ->
        val attention = PiscaTheme.domain.attention
        Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, attention.container, attention.onContainer) {
            Row(Modifier.padding(PiscaSpacing.space4), horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
                Icon(PiscaIcons.Warning, contentDescription = null)
                Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                    Text(
                        stringResource(Res.string.today_refused_title, tank.tank.name),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(stringResource(Res.string.today_refused_detail), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/** Les bacs qui n'ont aucun repas, et pourquoi. */
@Composable
private fun TanksWithoutMeals(
    tanks: List<TankDay>,
    onStock: (TankId) -> Unit,
) {
    tanks.forEach { day ->
        when (day) {
            is TankDay.Empty -> WithoutMeals(day, stringResource(Res.string.today_no_batch), onStock)
            is TankDay.UnknownSpecies -> WithoutMeals(day, stringResource(Res.string.today_unknown_species))
            is TankDay.Stocked -> if (day.plan.meals.isEmpty()) WithoutMeals(day, stringResource(Res.string.today_counted_empty))
        }
    }
}

@Composable
private fun WithoutMeals(
    day: TankDay,
    why: String,
    onStock: ((TankId) -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        Text(day.tank.name, style = MaterialTheme.typography.titleMedium)
        Text(why, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        onStock?.let { stock ->
            val spoken = stringResource(Res.string.today_stock_spoken, day.tank.name)
            OutlinedButton(
                onClick = { stock(day.tank.id) },
                modifier = Modifier.heightIn(min = PiscaLayout.touchTargetMin).semantics { contentDescription = spoken },
            ) { Text(stringResource(Res.string.today_stock)) }
        }
    }
}

/** Ce qui explique les quantités : une méthode encore proposée, un lendemain de refus. */
@Composable
private fun Notes(day: FarmDay) {
    val stocked = day.tanks.filterIsInstance<TankDay.Stocked>()
    val proposed = stocked.filter { it.proposed && it.plan.meals.isNotEmpty() }
    val reduced = stocked.filter { MealPlanSignal.ReducedAfterRefusal in it.plan.plan.signals }
    for ((tanks, text) in listOf(reduced to Res.string.today_reduced, proposed to Res.string.today_proposed)) {
        if (tanks.isEmpty()) continue
        Text(
            stringResource(text, tanks.joinToString { it.tank.name }),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
