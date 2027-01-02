package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_hour
import tech.foyang.pisca.feature.bacs.resources.bacs_hour_minutes
import tech.foyang.pisca.feature.bacs.resources.bacs_meal_at
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_calculated
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_no_times
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_own_percent
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_own_percent_unset
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_own_quantities
import tech.foyang.pisca.feature.bacs.resources.bacs_meals_satiety
import tech.foyang.pisca.feature.bacs.resources.bacs_percent
import tech.foyang.pisca.feature.bacs.resources.bacs_quantity_units
import tech.foyang.pisca.feature.bacs.resources.bacs_unit_box
import kotlin.math.roundToLong

/** La méthode du bac, avec le pourcentage de l'éleveur s'il en a choisi un. */
@Composable
internal fun wayText(
    mode: FeedingMode,
    choices: FeedingChoices,
): String =
    when (mode) {
        FeedingMode.Satiety -> {
            stringResource(Res.string.bacs_meals_satiety)
        }

        FeedingMode.Calculated -> {
            stringResource(Res.string.bacs_meals_calculated)
        }

        FeedingMode.OwnQuantities -> {
            stringResource(Res.string.bacs_meals_own_quantities)
        }

        FeedingMode.OwnPercent -> {
            choices.ownPct?.let { stringResource(Res.string.bacs_meals_own_percent, percentText(it)) }
                ?: stringResource(Res.string.bacs_meals_own_percent_unset)
        }
    }

/** Les heures de repas ; avec « Mes quantités », chacune avec la sienne, une par ligne. */
@Composable
internal fun timesText(
    mode: FeedingMode,
    choices: FeedingChoices,
    unitNames: Map<String, String?>,
): String {
    val hours = choices.times.map { hourText(it) }
    val own = if (mode == FeedingMode.OwnQuantities) choices.times.mapNotNull { choices.ownQuantities[it] } else emptyList()
    val quantities = own.map { quantityText(it, unitNames) }
    return when {
        hours.isEmpty() -> stringResource(Res.string.bacs_meals_no_times)
        quantities.size != hours.size -> hours.joinToString()
        else -> hours.zip(quantities).map { (hour, quantity) -> stringResource(Res.string.bacs_meal_at, hour, quantity) }.joinToString("\n")
    }
}

/** « 7 h », « 12 h 30 ». */
@Composable
internal fun hourText(time: LocalTime): String =
    if (time.minute == 0) {
        stringResource(Res.string.bacs_hour, time.hour.toString())
    } else {
        stringResource(Res.string.bacs_hour_minutes, time.hour.toString(), time.minute.toString().padStart(2, '0'))
    }

/** Des grammes, ou des unités de l'éleveur : « 1,5 × bol ». */
@Composable
internal fun quantityText(
    quantity: FeedQuantity,
    unitNames: Map<String, String?>,
): String =
    when (quantity) {
        is FeedQuantity.Grams -> {
            formattedWeight(quantity.grams)
        }

        is FeedQuantity.Units -> {
            val count =
                if (quantity.halfUnits % 2 == 0L) {
                    PiscaNumbers.group(quantity.halfUnits / 2)
                } else {
                    PiscaNumbers.decimal(quantity.halfUnits * TENTHS_PER_HALF, 1)
                }
            stringResource(Res.string.bacs_quantity_units, count, unitNames[quantity.unitId] ?: stringResource(Res.string.bacs_unit_box))
        }
    }

/** « 3 % », « 2,5 % » : les décimales utiles seulement. */
@Composable
private fun percentText(percent: Double): String {
    val hundredths = (percent * HUNDREDTHS).roundToLong()
    val decimals = PiscaNumbers.decimal(hundredths, 2)
    return stringResource(Res.string.bacs_percent, decimals.trimEnd('0').trimEnd(PiscaNumbers.DECIMAL_SEPARATOR))
}

private const val TENTHS_PER_HALF = 5L
private const val HUNDREDTHS = 100
