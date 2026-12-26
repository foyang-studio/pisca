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

    /** Des poissons vendus ou sortis du bac. */
    public data class Sale(
        override val date: LocalDate,
        val count: Long,
    ) : StockEvent

    /** Un comptage total : l'effectif réel ce jour-là, qui remplace l'estimation. */
    public data class Count(
        override val date: LocalDate,
        val count: Long,
    ) : StockEvent
}
