package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.husbandry.meanWeightG
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.money.formattedMoney
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_event_costs
import tech.foyang.pisca.feature.bacs.resources.bacs_event_costs_bags
import tech.foyang.pisca.feature.bacs.resources.bacs_event_costs_both
import tech.foyang.pisca.feature.bacs.resources.bacs_event_count
import tech.foyang.pisca.feature.bacs.resources.bacs_event_count_part
import tech.foyang.pisca.feature.bacs.resources.bacs_event_deaths
import tech.foyang.pisca.feature.bacs.resources.bacs_event_declared
import tech.foyang.pisca.feature.bacs.resources.bacs_event_declared_range
import tech.foyang.pisca.feature.bacs.resources.bacs_event_declared_unknown
import tech.foyang.pisca.feature.bacs.resources.bacs_event_meal
import tech.foyang.pisca.feature.bacs.resources.bacs_event_sale
import tech.foyang.pisca.feature.bacs.resources.bacs_event_sale_about
import tech.foyang.pisca.feature.bacs.resources.bacs_event_sale_both
import tech.foyang.pisca.feature.bacs.resources.bacs_event_weighing
import tech.foyang.pisca.feature.bacs.resources.bacs_event_weight_estimated

/** Ce qui est arrivé, en une ligne ; `null` pour ce que la fiche ne montre pas : l'appétit et la clôture. */
@Composable
internal fun eventText(
    entry: HusbandryEntry,
    unitNames: Map<String, String?>,
): String? =
    when (entry) {
        is HusbandryEntry.Meal -> {
            stringResource(Res.string.bacs_event_meal, hourText(entry.meal.time), quantityText(entry.meal.quantity, unitNames))
        }

        is HusbandryEntry.Deaths -> {
            stringResource(Res.string.bacs_event_deaths, PiscaNumbers.group(entry.count))
        }

        is HusbandryEntry.Sale -> {
            stringResource(Res.string.bacs_event_sale, soldText(entry))
        }

        is HusbandryEntry.Weighing -> {
            val guessed = entry.sample is WeighingSample.Estimated
            val template = if (guessed) Res.string.bacs_event_weight_estimated else Res.string.bacs_event_weighing
            stringResource(template, formattedWeight(entry.sample.meanWeightG))
        }

        is HusbandryEntry.Count -> {
            val template = if (entry.partial) Res.string.bacs_event_count_part else Res.string.bacs_event_count
            stringResource(template, PiscaNumbers.group(entry.count))
        }

        is HusbandryEntry.StockDeclared -> {
            declaredText(entry.range)
        }

        is HusbandryEntry.OpeningCosts -> {
            stringResource(Res.string.bacs_event_costs, costsText(entry))
        }

        is HusbandryEntry.Appetite, is HusbandryEntry.Closure -> {
            null
        }
    }

internal fun eventIcon(entry: HusbandryEntry): ImageVector =
    when (entry) {
        is HusbandryEntry.Meal, is HusbandryEntry.Appetite -> PiscaIcons.Feed
        is HusbandryEntry.Deaths -> PiscaIcons.Mortality
        is HusbandryEntry.Sale -> PiscaIcons.Sale
        is HusbandryEntry.Weighing -> PiscaIcons.Weigh
        is HusbandryEntry.OpeningCosts -> PiscaIcons.Expense
        is HusbandryEntry.Count, is HusbandryEntry.StockDeclared, is HusbandryEntry.Closure -> PiscaIcons.Tank
    }

/** « 40 », « 24 kg », ou « environ 40, soit 24 kg ». */
@Composable
private fun soldText(sale: HusbandryEntry.Sale): String {
    val count =
        sale.count?.let {
            val written = PiscaNumbers.group(it)
            if (sale.countEstimated) stringResource(Res.string.bacs_event_sale_about, written) else written
        }
    val weight = sale.weightG?.let { formattedWeight(it) }
    return if (count != null && weight != null) {
        stringResource(Res.string.bacs_event_sale_both, count, weight)
    } else {
        count ?: weight.orEmpty()
    }
}

@Composable
private fun declaredText(range: LongRange?): String =
    when {
        range == null -> {
            stringResource(Res.string.bacs_event_declared_unknown)
        }

        range.first == range.last -> {
            stringResource(Res.string.bacs_event_declared, PiscaNumbers.group(range.first))
        }

        else -> {
            stringResource(Res.string.bacs_event_declared_range, PiscaNumbers.group(range.first), PiscaNumbers.group(range.last))
        }
    }

/** « 9 sacs d'aliment à 19 500 F, et 5 000 F d'autres dépenses », sans ce qui est nul. */
@Composable
private fun costsText(costs: HusbandryEntry.OpeningCosts): String {
    val others = formattedMoney(costs.otherSpending)
    if (costs.feedBags == 0L) return others
    val bags = stringResource(Res.string.bacs_event_costs_bags, PiscaNumbers.group(costs.feedBags), formattedMoney(costs.bagPrice))
    return if (costs.otherSpending.minor == 0L) bags else stringResource(Res.string.bacs_event_costs_both, bags, others)
}
