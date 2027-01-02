package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.ui.format.batchInBrief
import tech.foyang.pisca.core.ui.format.stockInBrief
import tech.foyang.pisca.feature.bacs.resources.Res
import tech.foyang.pisca.feature.bacs.resources.bacs_ago
import tech.foyang.pisca.feature.bacs.resources.bacs_ago_today
import tech.foyang.pisca.feature.bacs.resources.bacs_ago_yesterday
import tech.foyang.pisca.feature.bacs.resources.bacs_basis
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_count
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_declared
import tech.foyang.pisca.feature.bacs.resources.bacs_basis_start

/** Un lot en une ligne : « Jour 12 · environ 235 dans le bac ». Sans modèle de l'espèce, le jour seul. */
@Composable
internal fun inBrief(current: CurrentBatch): String =
    batchInBrief(
        current.day,
        current.stock?.let { stockInBrief(it.fish.valueOrNull, (it as? StockReading.Unknown)?.atLeast) },
    )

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
