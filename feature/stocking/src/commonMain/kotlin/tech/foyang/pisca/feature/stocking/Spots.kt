package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.Modifier
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem

/** Les parties du formulaire où une réponse peut être à corriger, dans l'ordre de l'écran. */
internal enum class Spot(
    /** Vrai si la réponse à corriger est dans la partie repliée au départ : elle doit s'ouvrir. */
    val folded: Boolean = false,
) {
    Date,
    Count,
    Weight,
    Bought(folded = true),
    Gone(folded = true),
    Spent(folded = true),

    /** « Ce que Pisca comprend » : il dit le calcul qui ne tombe pas juste. */
    Summary(folded = true),
}

/** Où se corrige ce problème, avec cette saisie. */
internal fun StockingProblem.spot(entry: StockingEntry): Spot =
    when (this) {
        StockingProblem.DateMissing, StockingProblem.DateInFuture -> Spot.Date
        StockingProblem.StartCountMissing, StockingProblem.RangeIncomplete, StockingProblem.RangeReversed -> Spot.Count
        StockingProblem.StartCountZero -> if (entry.underWay && entry.headcount != Headcount.FromStart) Spot.Bought else Spot.Count
        StockingProblem.MeanWeightZero -> Spot.Weight
        StockingProblem.StockedWeightZero, StockingProblem.TargetWeightZero -> Spot.Bought
        StockingProblem.SaleWithoutQuantity -> Spot.Gone
        StockingProblem.BagsIncomplete -> Spot.Spent
        StockingProblem.MoreGoneThanStocked -> Spot.Summary
    }

/** Ce qui amène une partie du formulaire sous les yeux. */
internal class Spots {
    private val requesters = Spot.entries.associateWith { BringIntoViewRequester() }

    fun mark(spot: Spot): Modifier = Modifier.bringIntoViewRequester(requesters.getValue(spot))

    suspend fun show(spot: Spot) = requesters.getValue(spot).bringIntoView()
}
