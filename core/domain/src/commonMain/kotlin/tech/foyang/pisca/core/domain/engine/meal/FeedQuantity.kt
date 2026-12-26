package tech.foyang.pisca.core.domain.engine.meal

import kotlin.math.roundToLong

/** Une quantité d'aliment : en grammes, ou dans l'unité de l'éleveur tant que son poids n'est pas connu (CA-29.3). */
public sealed interface FeedQuantity {
    public val isZero: Boolean

    public data class Grams(
        val grams: Long,
    ) : FeedQuantity {
        init {
            require(grams >= 0) { "quantité négative : $grams" }
        }

        override val isZero: Boolean get() = grams == 0L
    }

    /** [halfUnits] demi-unités de l'unité [unitId] (bol, boîte, gobelet, seau) : ses grammes sont absents, pas nuls. */
    public data class Units(
        val halfUnits: Long,
        val unitId: String,
    ) : FeedQuantity {
        init {
            require(halfUnits >= 0) { "quantité négative : $halfUnits" }
        }

        override val isZero: Boolean get() = halfUnits == 0L
    }
}

/** La même quantité multipliée par [factor], au gramme ou à la demi-unité la plus proche. */
internal fun FeedQuantity.times(factor: Double): FeedQuantity =
    when (this) {
        is FeedQuantity.Grams -> copy(grams = (grams * factor).roundToLong())
        is FeedQuantity.Units -> copy(halfUnits = (halfUnits * factor).roundToLong())
    }
