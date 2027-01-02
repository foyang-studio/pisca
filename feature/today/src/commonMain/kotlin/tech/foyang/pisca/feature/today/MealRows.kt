package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.FeedButton
import tech.foyang.pisca.core.designsystem.components.FeedState
import tech.foyang.pisca.core.designsystem.components.SatietyFeedControl
import tech.foyang.pisca.core.designsystem.components.TaskRow
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterScene
import tech.foyang.pisca.core.domain.engine.meal.MealBasis
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.weight.spokenWeight
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_fed
import tech.foyang.pisca.feature.today.resources.today_fed_spoken
import tech.foyang.pisca.feature.today.resources.today_less
import tech.foyang.pisca.feature.today.resources.today_meal
import tech.foyang.pisca.feature.today.resources.today_meal_spoken
import tech.foyang.pisca.feature.today.resources.today_meal_unrecorded_spoken
import tech.foyang.pisca.feature.today.resources.today_more
import tech.foyang.pisca.feature.today.resources.today_other
import tech.foyang.pisca.feature.today.resources.today_quantity_unknown

/** Le repas à donner maintenant : l'heure et le bac sous l'eau, comme une carte de Bacs, puis son bouton sur toute la largeur. */
@Composable
internal fun DueMeal(
    day: FarmDay,
    line: MealLine,
    entry: DayEntry,
    actions: DayActions,
    clock: WaterClock,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface),
    ) {
        WaterScene(clock, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Text(
                    stringResource(Res.string.today_meal, hourText(line.meal.planned.time), line.tank.tank.name),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(day.basisText(line), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (line.meal.planned.basis !is MealBasis.Fasting) {
            Column(
                Modifier
                    .padding(horizontal = PiscaSpacing.space4)
                    .padding(top = PiscaSpacing.space3, bottom = PiscaSpacing.space1),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FeedControl(day, line, entry, actions)
                TextButton({ actions.open(line.key) }, Modifier.heightIn(min = PiscaLayout.touchTargetMin)) {
                    Text(stringResource(Res.string.today_other), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/** « À satiété », « − » et « + » corrigent avant de valider (CA-20b.3) ; ailleurs, la quantité est une consigne. */
@Composable
private fun FeedControl(
    day: FarmDay,
    line: MealLine,
    entry: DayEntry,
    actions: DayActions,
) {
    if (line.tank.plan.feeding.mode != FeedingMode.Satiety) {
        Feed(day, line, entry, actions, FeedState.Due, Modifier.fillMaxWidth())
        return
    }
    SatietyFeedControl(
        feedButton = { Feed(day, line, entry, actions, FeedState.Due, Modifier.fillMaxWidth()) },
        referenceText = referenceText(line),
        lessSpoken = stringResource(Res.string.today_less),
        moreSpoken = stringResource(Res.string.today_more),
        onLess = { actions.adjust(line.key, up = false) },
        onMore = { actions.adjust(line.key, up = true) },
        lessEnabled = entry.quantity(day, line)?.isZero == false,
    )
}

/** Un repas pas encore noté, ou à venir : une ligne, et le même geste. */
@Composable
internal fun WaitingMeal(
    day: FarmDay,
    line: MealLine,
    entry: DayEntry,
    actions: DayActions,
) {
    val fasting = line.meal.planned.basis is MealBasis.Fasting
    val detail = if (fasting) day.basisText(line) else day.expectedText(line, entry.quantity(day, line)?.takeIf { !it.isZero })
    val time = hourSpoken(line.meal.planned.time)
    val spoken = if (line.moment == MealMoment.Unrecorded) stringResource(Res.string.today_meal_unrecorded_spoken, time) else time
    TaskRow(
        time = hourText(line.meal.planned.time),
        title = line.tank.tank.name,
        detail = detail,
        state = TaskState.Upcoming,
        spokenText = stringResource(Res.string.today_meal_spoken, spoken, line.tank.tank.name, detail),
        onClick = if (fasting) null else ({ actions.open(line.key) }),
        action = if (fasting) null else ({ Feed(day, line, entry, actions, FeedState.Upcoming) }),
    )
}

@Composable
private fun Feed(
    day: FarmDay,
    line: MealLine,
    entry: DayEntry,
    actions: DayActions,
    state: FeedState,
    modifier: Modifier = Modifier,
) {
    val quantity = entry.quantity(day, line)?.takeIf { !it.isZero }
    val unknown = stringResource(Res.string.today_quantity_unknown)
    val spoken = if (quantity == null) unknown else day.quantityText(line, quantity) { spokenWeight(it) }
    FeedButton(
        state = if (line.key in entry.saving) FeedState.Disabled else state,
        label = stringResource(Res.string.today_fed),
        spokenText = stringResource(Res.string.today_fed_spoken, line.tank.tank.name, spoken, hourSpoken(line.meal.planned.time)),
        onFeed = { actions.feed(line.key) },
        modifier = modifier,
        quantity = if (quantity == null) unknown else day.quantityText(line, quantity),
        onFeedOtherwise = { actions.open(line.key) },
    )
}
