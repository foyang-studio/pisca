package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.Money

/**
 * Le coût engagé d'un lot repris en cours de cycle (CA-10.1, CA-10.2) : les alevins (nombre × prix d'un alevin),
 * l'aliment déjà acheté (sacs × prix du sac) et les autres dépenses, saisies en un total. Une somme exacte.
 */
public object EngagedCost {
    public fun of(
        fingerlings: Long,
        fingerlingPrice: Money,
        feedBags: Long,
        bagPrice: Money,
        otherSpending: Money,
    ): Money {
        require(fingerlings >= 0 && feedBags >= 0) { "nombres positifs ou nuls attendus" }
        return times(fingerlingPrice, fingerlings) + times(bagPrice, feedBags) + otherSpending
    }

    private fun times(
        price: Money,
        count: Long,
    ): Money {
        val product = price.minor * count
        if (count != 0L && product / count != price.minor) throw ArithmeticException("dépassement : ${price.minor} × $count")
        return Money(product, price.currency)
    }
}
