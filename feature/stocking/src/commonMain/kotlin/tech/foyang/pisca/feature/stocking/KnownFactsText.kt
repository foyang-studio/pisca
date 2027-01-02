package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.money.formattedMoney
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_known_bag_price
import tech.foyang.pisca.feature.stocking.resources.stocking_known_bags
import tech.foyang.pisca.feature.stocking.resources.stocking_known_deaths
import tech.foyang.pisca.feature.stocking.resources.stocking_known_each
import tech.foyang.pisca.feature.stocking.resources.stocking_known_other
import tech.foyang.pisca.feature.stocking.resources.stocking_known_sales
import tech.foyang.pisca.feature.stocking.resources.stocking_known_sold
import tech.foyang.pisca.feature.stocking.resources.stocking_known_sold_weight
import tech.foyang.pisca.feature.stocking.resources.stocking_known_start
import tech.foyang.pisca.feature.stocking.resources.stocking_known_target

/** Ce que la partie repliée contient déjà, en quelques mots : un chiffre du bilan ne vient jamais d'un champ oublié. */
@Composable
internal fun knownFacts(
    entry: StockingEntry,
    currency: CurrencyCode,
): List<String> = bought(entry, currency) + if (entry.underWay) gone(entry, currency) + spent(entry, currency) else emptyList()

@Composable
private fun bought(
    entry: StockingEntry,
    currency: CurrencyCode,
): List<String> =
    listOfNotNull(
        entry.stockedCount
            ?.takeIf { entry.underWay && entry.headcount != Headcount.FromStart }
            ?.let { text(Res.string.stocking_known_start, PiscaNumbers.group(it)) },
        entry.stockedWeightG?.let { text(Res.string.stocking_known_each, formattedWeight(it)) },
        entry.unitPrice?.let { text(Res.string.stocking_known_each, formattedMoney(Money(it, currency))) },
        entry.targetWeightG?.takeIf { entry.underWay }?.let { text(Res.string.stocking_known_target, formattedWeight(it)) },
    )

@Composable
private fun gone(
    entry: StockingEntry,
    currency: CurrencyCode,
): List<String> =
    listOfNotNull(
        entry.deaths?.let { counted(Res.plurals.stocking_known_deaths, it) },
        entry.soldCount?.let { counted(Res.plurals.stocking_known_sold, it) },
        entry.soldWeightG?.let { text(Res.string.stocking_known_sold_weight, formattedWeight(it)) },
        entry.soldTotal?.let { text(Res.string.stocking_known_sales, formattedMoney(Money(it, currency))) },
    )

@Composable
private fun spent(
    entry: StockingEntry,
    currency: CurrencyCode,
): List<String> =
    listOfNotNull(
        entry.feedBags?.let { counted(Res.plurals.stocking_known_bags, it) },
        entry.bagPrice?.let { text(Res.string.stocking_known_bag_price, formattedMoney(Money(it, currency))) },
        entry.otherSpending?.let { text(Res.string.stocking_known_other, formattedMoney(Money(it, currency))) },
    )

@Composable
private fun text(
    resource: StringResource,
    value: String,
): String = stringResource(resource, value)

@Composable
private fun counted(
    resource: PluralStringResource,
    count: Long,
): String = pluralStringResource(resource, count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), PiscaNumbers.group(count))
