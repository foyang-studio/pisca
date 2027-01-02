package tech.foyang.pisca.feature.today

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealBasis
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_appetite_fast
import tech.foyang.pisca.feature.today.resources.today_appetite_left
import tech.foyang.pisca.feature.today.resources.today_appetite_refused
import tech.foyang.pisca.feature.today.resources.today_basis_calculated
import tech.foyang.pisca.feature.today.resources.today_basis_days
import tech.foyang.pisca.feature.today.resources.today_basis_fasting
import tech.foyang.pisca.feature.today.resources.today_basis_first
import tech.foyang.pisca.feature.today.resources.today_basis_own
import tech.foyang.pisca.feature.today.resources.today_basis_percent
import tech.foyang.pisca.feature.today.resources.today_basis_share
import tech.foyang.pisca.feature.today.resources.today_basis_unknown
import tech.foyang.pisca.feature.today.resources.today_basis_yesterday
import tech.foyang.pisca.feature.today.resources.today_boxes
import tech.foyang.pisca.feature.today.resources.today_given_at
import tech.foyang.pisca.feature.today.resources.today_hour
import tech.foyang.pisca.feature.today.resources.today_hour_minutes
import tech.foyang.pisca.feature.today.resources.today_hour_minutes_spoken
import tech.foyang.pisca.feature.today.resources.today_hour_spoken
import tech.foyang.pisca.feature.today.resources.today_pellet
import tech.foyang.pisca.feature.today.resources.today_reference
import tech.foyang.pisca.feature.today.resources.today_reference_no_weight
import tech.foyang.pisca.feature.today.resources.today_reference_unknown
import tech.foyang.pisca.feature.today.resources.today_to_tell
import tech.foyang.pisca.feature.today.resources.today_units_named
import tech.foyang.pisca.feature.today.resources.today_unrecorded_detail
import tech.foyang.pisca.feature.today.resources.today_unrecorded_unknown
import tech.foyang.pisca.feature.today.resources.today_with_weight

/** « 7 h », « 12 h 05 ». */
@Composable
internal fun hourText(time: LocalTime): String =
    if (time.minute == 0) {
        stringResource(Res.string.today_hour, time.hour.toString())
    } else {
        stringResource(Res.string.today_hour_minutes, time.hour.toString(), time.minute.toString().padStart(2, '0'))
    }

/** « 7 heures », pour TalkBack. */
@Composable
internal fun hourSpoken(time: LocalTime): String =
    if (time.minute == 0) {
        stringResource(Res.string.today_hour_spoken, time.hour.toString())
    } else {
        stringResource(Res.string.today_hour_minutes_spoken, time.hour.toString(), time.minute.toString())
    }

/** « 2,1 kg · 11,5 boîtes », ou « 11,5 boîtes · 2,1 kg » : d'abord ce que l'éleveur mesure, puis l'autre s'il se connaît. */
@Composable
internal fun FarmDay.quantityText(
    line: MealLine,
    quantity: FeedQuantity,
    weight: @Composable (Long) -> String = { formattedWeight(it) },
): String {
    val (first, second) =
        when (quantity) {
            is FeedQuantity.Grams -> {
                weight(quantity.grams) to
                    inMeasure(line.meal, quantity.grams)?.takeIf { !quantity.isZero }?.let { unitsText(it) }
            }

            is FeedQuantity.Units -> {
                unitsText(quantity) to grams(line.meal, quantity).valueOrNull?.let { weight(it) }
            }
        }
    return if (second == null) first else stringResource(Res.string.today_with_weight, first, second)
}

/** « 11,5 boîtes », ou « 1,5 × bol » avec le nom que l'éleveur lui donne. */
@Composable
private fun FarmDay.unitsText(quantity: FeedQuantity.Units): String {
    val whole = quantity.halfUnits / 2
    val count =
        if (quantity.halfUnits % 2 ==
            0L
        ) {
            PiscaNumbers.group(whole)
        } else {
            PiscaNumbers.decimal(quantity.halfUnits * TENTHS_PER_HALF, 1)
        }
    val name = units.find { it.id.value == quantity.unitId }?.name
    // « 1,5 boîte » : en français, le pluriel commence à deux.
    return if (name == null) {
        pluralStringResource(Res.plurals.today_boxes, if (whole < 2) 1 else 2, count)
    } else {
        stringResource(Res.string.today_units_named, count, name)
    }
}

/** Ce que le bouton d'une ligne enregistrera : on ne valide jamais une quantité sans l'avoir lue. */
@Composable
internal fun FarmDay.expectedText(
    line: MealLine,
    quantity: FeedQuantity?,
): String {
    val waiting = line.moment == MealMoment.Unrecorded
    return when {
        quantity != null && waiting -> stringResource(Res.string.today_unrecorded_detail, quantityText(line, quantity))
        quantity != null -> quantityText(line, quantity)
        waiting -> stringResource(Res.string.today_unrecorded_unknown)
        else -> stringResource(Res.string.today_to_tell)
    }
}

/** D'où vient la quantité proposée, et le granulé qui convient. */
@Composable
internal fun FarmDay.basisText(line: MealLine): String {
    val basis =
        when (
            val source =
                line.meal.planned.basis
                    .takeIf { line.meal.planned.quantity is Reading.Known }
        ) {
            null -> stringResource(Res.string.today_basis_unknown)
            is MealBasis.SameMeal -> sameMealText(source.on.daysUntil(readAt.date))
            is MealBasis.SharedDay -> stringResource(Res.string.today_basis_share)
            MealBasis.ReferenceToAdjust -> stringResource(Res.string.today_basis_first)
            MealBasis.CalculatedRation -> stringResource(Res.string.today_basis_calculated)
            MealBasis.OwnPercentage -> stringResource(Res.string.today_basis_percent)
            MealBasis.OwnQuantity -> stringResource(Res.string.today_basis_own)
            is MealBasis.Fasting -> stringResource(Res.string.today_basis_fasting)
        }
    val pellet =
        line.tank.plan.plan.pelletMm
            .valueOrNull
            ?.takeIf { line.meal.planned.basis !is MealBasis.Fasting } ?: return basis
    return stringResource(Res.string.today_pellet, basis, pellet.replace('.', PiscaNumbers.DECIMAL_SEPARATOR).replace("-", "\u2013"))
}

@Composable
private fun sameMealText(daysAgo: Int): String =
    if (daysAgo <=
        1
    ) {
        stringResource(Res.string.today_basis_yesterday)
    } else {
        pluralStringResource(Res.plurals.today_basis_days, daysAgo, daysAgo)
    }

/** La ration calculée de ce repas, à côté de ce que l'éleveur donne (CA-20b.4) ; sinon ce qui manque pour la connaître. */
@Composable
internal fun referenceText(line: MealLine): String =
    when (val reference = line.meal.planned.referenceG) {
        is Reading.Known -> {
            stringResource(Res.string.today_reference, formattedWeight(reference.value))
        }

        is Reading.Unknown -> {
            stringResource(
                if (Missing.FishCount in
                    reference.missing
                ) {
                    Res.string.today_reference_unknown
                } else {
                    Res.string.today_reference_no_weight
                },
            )
        }
    }

/** « Nourri à 7 h 05 · 3 boîtes · 540 g ». */
@Composable
internal fun FarmDay.givenText(
    line: MealLine,
    fed: HusbandryEvent,
): String {
    val at = hourText(fed.at.toLocalDateTime(TimeZone.of(farm.timeZone)).time)
    val quantity = (fed.entry as? HusbandryEntry.Meal)?.meal?.quantity ?: return at
    return stringResource(Res.string.today_given_at, at, quantityText(line, quantity))
}

@Composable
internal fun appetiteText(appetite: Appetite): String =
    stringResource(
        when (appetite) {
            Appetite.AteFast -> Res.string.today_appetite_fast
            Appetite.Leftover -> Res.string.today_appetite_left
            Appetite.Refused -> Res.string.today_appetite_refused
        },
    )

private const val TENTHS_PER_HALF = 5L
