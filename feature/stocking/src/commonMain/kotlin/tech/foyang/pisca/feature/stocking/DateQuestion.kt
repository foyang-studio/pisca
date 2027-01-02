package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.domain.stocking.StockingProblem
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.Question
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.screen.clearOfFold
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_date
import tech.foyang.pisca.feature.stocking.resources.stocking_date_ago
import tech.foyang.pisca.feature.stocking.resources.stocking_date_cancel
import tech.foyang.pisca.feature.stocking.resources.stocking_date_empty
import tech.foyang.pisca.feature.stocking.resources.stocking_date_first
import tech.foyang.pisca.feature.stocking.resources.stocking_date_format
import tech.foyang.pisca.feature.stocking.resources.stocking_date_hint
import tech.foyang.pisca.feature.stocking.resources.stocking_date_ok
import tech.foyang.pisca.feature.stocking.resources.stocking_date_today
import tech.foyang.pisca.feature.stocking.resources.stocking_months
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_date
import tech.foyang.pisca.feature.stocking.resources.stocking_problem_date_future

/** Le jour de mise en bac. [day] est le jour du cycle, si la date est passée. */
@Composable
internal fun DateQuestion(
    date: LocalDate?,
    today: LocalDate,
    day: Int?,
    problems: List<StockingProblem>,
    onChange: (LocalDate) -> Unit,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    Question(stringResource(Res.string.stocking_date)) {
        OutlinedButton({ picking = true }, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical)) {
            Text(date?.let { writtenDate(it) } ?: stringResource(Res.string.stocking_date_empty))
        }
        when {
            StockingProblem.DateMissing in problems -> ErrorText(stringResource(Res.string.stocking_problem_date))
            StockingProblem.DateInFuture in problems -> ErrorText(stringResource(Res.string.stocking_problem_date_future))
            day == null -> QuietText(stringResource(Res.string.stocking_date_hint))
            day == 0 -> QuietText(stringResource(Res.string.stocking_date_today))
            else -> QuietText(pluralStringResource(Res.plurals.stocking_date_ago, day, day))
        }
    }
    if (picking) {
        DateDialog(date, today, onDismiss = { picking = false }) {
            onChange(it)
            picking = false
        }
    }
}

/** Le calendrier de Material : aucun jour après [today] ne s'y choisit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(
    date: LocalDate?,
    today: LocalDate,
    onDismiss: () -> Unit,
    onPick: (LocalDate) -> Unit,
) {
    val past =
        remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = dateOf(utcTimeMillis) <= today

                override fun isSelectableYear(year: Int): Boolean = year <= today.year
            }
        }
    val picker =
        rememberDatePickerState(
            initialSelectedDateMillis = date?.millis(),
            initialDisplayedMonthMillis = (date ?: today).millis(),
            yearRange = today.year - YEARS_BACK..today.year,
            selectableDates = past,
        )
    val picked = picker.selectedDateMillis?.let(::dateOf)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.clearOfFold(),
        confirmButton = {
            TextButton({ picked?.let(onPick) }, enabled = picked != null) { Text(stringResource(Res.string.stocking_date_ok)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(Res.string.stocking_date_cancel)) } },
    ) { DatePicker(picker) }
}

/** « 20 juillet 2026 », « 1er août 2026 ». */
@Composable
internal fun writtenDate(date: LocalDate): String {
    val day = if (date.day == 1) stringResource(Res.string.stocking_date_first) else date.day.toString()
    val month = stringArrayResource(Res.array.stocking_months).getOrElse(date.month.number - 1) { "" }
    return stringResource(Res.string.stocking_date_format, day, month, date.year.toString())
}

/** Le calendrier compte en minuits UTC : la date y est un nombre de jours, sans fuseau. */
internal fun LocalDate.millis(): Long = toEpochDays() * MILLIS_PER_DAY

internal fun dateOf(millis: Long): LocalDate = LocalDate.fromEpochDays(millis.floorDiv(MILLIS_PER_DAY))

private const val MILLIS_PER_DAY = 86_400_000L

/** Assez loin pour un lot tardif ; le calendrier reste court à parcourir. */
private const val YEARS_BACK = 5
