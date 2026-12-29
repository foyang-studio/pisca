package tech.foyang.pisca.core.domain.engine.stock

import kotlinx.datetime.LocalDate

/** Ce qui change l'effectif d'un bac après sa mise en charge, à la date de la ferme. */
public sealed interface StockEvent {
    public val date: LocalDate

    /** Des morts déclarés. */
    public data class Deaths(
        override val date: LocalDate,
        val count: Long,
    ) : StockEvent

    /** Des poissons vendus ou sortis du bac. [estimated] : vendus au kilo, leur nombre est déduit du poids moyen. */
    public data class Sale(
        override val date: LocalDate,
        val count: Long,
        val estimated: Boolean = false,
    ) : StockEvent

    /** Un comptage total : l'effectif réel ce jour-là, qui remplace l'estimation. */
    public data class Count(
        override val date: LocalDate,
        val count: Long,
    ) : StockEvent

    /** Un comptage partiel : on a vu au moins [count] poissons. Il prouve un minimum, il ne remplace rien. */
    public data class PartialCount(
        override val date: LocalDate,
        val count: Long,
    ) : StockEvent

    /** L'éleveur déclare « entre [low] et [high] » (CA-10.6). */
    public data class Declared(
        override val date: LocalDate,
        val low: Long,
        val high: Long,
    ) : StockEvent {
        init {
            require(low in 0..high) { "fourchette déclarée incohérente : $low à $high" }
        }
    }

    /** L'éleveur déclare « je ne sais pas » (CA-10.6). */
    public data class DeclaredUnknown(
        override val date: LocalDate,
    ) : StockEvent
}
