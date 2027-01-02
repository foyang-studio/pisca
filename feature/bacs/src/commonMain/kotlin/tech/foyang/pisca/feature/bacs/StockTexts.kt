package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_ago
import tech.foyang.pisca.feature.bacs.resources.bacs_ago_today
import tech.foyang.pisca.feature.bacs.resources.bacs_ago_yesterday
import tech.foyang.pisca.feature.bacs.resources.bacs_basis
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_count
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_declared
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_start
import tech.foyang.pisca.feature.bacs.resources.bacs_day
import tech.foyang.pisca.feature.bacs.resources.bacs_status
import tech.foyang.pisca.feature.bacs.resources.bacs_stock_about
import tech.foyang.pisca.feature.bacs.resources.bacs_stock_at_least
import tech.foyang.pisca.feature.bacs.resources.bacs_stock_exact
import tech.foyang.pisca.feature.bacs.resources.bacs_stock_unknown

/** Un lot en une ligne : « Jour 12 · environ 235 dans le bac ». Sans modèle de l'espèce, le jour seul. */
@Composable
internal fun inBrief(current: CurrentBatch): String {
    val day = stringResource(Res.string.bacs_day, current.day.toString())
    return current.stock?.let { stringResource(Res.string.bacs_status, day, inBrief(it)) } ?: day
}

@Composable
private fun inBrief(stock: StockReading): String =
    when (stock) {
        is StockReading.Known -> {
            val fish = stock.estimate.fish
            val template = if (fish.isExact) Res.string.bacs_stock_exact else Res.string.bacs_stock_about
            stringResource(template, PiscaNumbers.group(fish.value))
        }

        is StockReading.Unknown -> {
            stock.atLeast?.let { stringResource(Res.string.bacs_stock_at_least, PiscaNumbers.group(it)) }
                ?: stringResource(Res.string.bacs_stock_unknown)
        }
    }

/** D'où vient l'effectif, et de quand : « d'après ton comptage, il y a 3 jours ». */
@Composable
internal fun basisText(estimate: StockEstimate): String {
    val source =
        when (estimate.basis) {
            EstimateBasis.Count -> Res.string.bacs_basis_count
            EstimateBasis.Declared -> Res.string.bacs_basis_declared
            EstimateBasis.Default, EstimateBasis.Weighing, EstimateBasis.Curve -> Res.string.bacs_basis_start
        }
    return stringResource(Res.string.bacs_basis, stringResource(source), ago(estimate.daysSinceCount))
}

/** « aujourd'hui », « hier », « il y a 12 jours ». Une horloge reculée ne met rien dans l'avenir. */
@Composable
internal fun ago(days: Int): String =
    when {
        days <= 0 -> stringResource(Res.string.bacs_ago_today)
        days == 1 -> stringResource(Res.string.bacs_ago_yesterday)
        else -> stringResource(Res.string.bacs_ago, days.toString())
    }
