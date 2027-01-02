package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.money.EstimateText
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_batch
import tech.foyang.pisca.feature.bacs.resources.bacs_count
import tech.foyang.pisca.feature.bacs.resources.bacs_count_at_least
import tech.foyang.pisca.feature.bacs.resources.bacs_count_no_model
import tech.foyang.pisca.feature.bacs.resources.bacs_count_unknown
import tech.foyang.pisca.feature.bacs.resources.bacs_day
import tech.foyang.pisca.feature.bacs.resources.bacs_event_takeover
import tech.foyang.pisca.feature.bacs.resources.bacs_events
import tech.foyang.pisca.feature.bacs.resources.bacs_meals
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_change
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_economy
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_pace
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_times
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_way
import tech.foyang.pisca.feature.bacs.resources.bacs_no_event
import tech.foyang.pisca.feature.bacs.resources.bacs_species
import tech.foyang.pisca.feature.bacs.resources.bacs_start_count

@Composable
internal fun BatchSection(current: CurrentBatch) {
    Section(stringResource(Res.string.bacs_batch)) {
        Text(stringResource(Res.string.bacs_day, current.day.toString()), style = MaterialTheme.typography.headlineMedium)
        Stock(current.stock)
        current.speciesNames[LANGUAGE]?.let { Fact(stringResource(Res.string.bacs_species), it) }
        current.batch.details.stockedCount
            ?.let { Fact(stringResource(Res.string.bacs_start_count), PiscaNumbers.group(it)) }
    }
}

/** L'effectif avec sa fourchette et sa source, ou ce qui empêche de le dire : aucun chiffre n'est inventé. */
@Composable
private fun Stock(stock: StockReading?) {
    when (stock) {
        is StockReading.Known -> {
            Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Quiet(stringResource(Res.string.bacs_count))
                EstimateText(stock.estimate.fish, basisText(stock.estimate))
            }
        }

        is StockReading.Unknown -> {
            val floor = stock.atLeast
            Text(
                if (floor == null) {
                    stringResource(Res.string.bacs_count_unknown)
                } else {
                    stringResource(Res.string.bacs_count_at_least, PiscaNumbers.group(floor))
                },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        null -> {
            Text(stringResource(Res.string.bacs_count_no_model), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
internal fun MealSection(
    sheet: TankSheet,
    onFeeding: () -> Unit,
) {
    val mode = sheet.overview.tank.feedingMode
    Section(stringResource(Res.string.bacs_meals)) {
        Fact(stringResource(Res.string.bacs_meals_way), wayText(mode, sheet.feeding))
        Fact(stringResource(Res.string.bacs_meals_times), timesText(mode, sheet.feeding, sheet.unitNames))
        if (sheet.feeding.pace == FeedingPace.Economy) {
            Fact(stringResource(Res.string.bacs_meals_pace), stringResource(Res.string.bacs_meals_economy))
        }
        OutlinedButton(onFeeding, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin)) {
            Text(stringResource(Res.string.bacs_meals_change))
        }
    }
}

@Composable
internal fun EventSection(
    sheet: TankSheet,
    today: LocalDate,
) {
    Section(stringResource(Res.string.bacs_events)) {
        if (sheet.events.isEmpty()) Text(stringResource(Res.string.bacs_no_event), style = MaterialTheme.typography.bodyLarge)
        sheet.events.take(LATEST).forEach { event ->
            eventText(event.entry, sheet.unitNames)?.let { EventRow(eventIcon(event.entry), it, whenText(event, today)) }
        }
    }
}

/** Une reprise résume des semaines : elle n'a pas de jour à elle. */
@Composable
private fun whenText(
    event: HusbandryEvent,
    today: LocalDate,
): String =
    if (event.source == RecordSource.Takeover) {
        stringResource(Res.string.bacs_event_takeover)
    } else {
        ago(event.date.daysUntil(today))
    }

@Composable
private fun Section(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        RowGroup {
            Column(
                Modifier.fillMaxWidth().padding(PiscaSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
                content = content,
            )
        }
    }
}

@Composable
private fun Fact(
    name: String,
    value: String,
) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Quiet(name)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun EventRow(
    icon: ImageVector,
    what: String,
    day: String,
) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(what, style = MaterialTheme.typography.bodyLarge)
            Quiet(day)
        }
    }
}

@Composable
private fun Quiet(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Les derniers événements que montre la fiche ; le journal complet du lot aura son écran. */
private const val LATEST = 5

/** La langue de l'app : le français, seul jusqu'à l'arrivée des autres. */
private const val LANGUAGE = "fr"
