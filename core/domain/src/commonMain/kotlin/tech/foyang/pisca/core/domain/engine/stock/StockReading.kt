package tech.foyang.pisca.core.domain.engine.stock

import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.model.Estimate

/** L'effectif d'un bac : estimé, ou « sans valeur », ce qui n'est pas zéro (CA-10.6, ADR-006 §5). */
public sealed interface StockReading {
    /** Ce que lisent les moteurs qui dépendent de l'effectif : inconnu ici, inconnu chez eux ([Reading]). */
    public val fish: Reading<Estimate>

    public data class Known(
        val estimate: StockEstimate,
    ) : StockReading {
        override val fish: Reading<Estimate> get() = Reading.Known(estimate.fish)
    }

    /** [atLeast] est le minimum prouvé par un comptage partiel, « au moins 130 » ; `null` sans aucun comptage. */
    public data class Unknown(
        val atLeast: Long?,
    ) : StockReading {
        override val fish: Reading<Estimate> get() = Reading.unknown(Missing.FishCount)
    }
}

/** L'écart d'un comptage total de [counted] poissons contre l'estimation d'avant (CA-82.1) ; `null` si elle était inconnue. */
public fun StockReading.gapTo(counted: Long): Long? =
    when (this) {
        is StockReading.Known -> counted - estimate.fish.value
        is StockReading.Unknown -> null
    }
