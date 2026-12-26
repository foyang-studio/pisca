package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.GRAMS_PER_KG
import tech.foyang.pisca.core.model.Money
import kotlin.math.roundToLong

/**
 * La biomasse d'un bac et sa valeur sur pied (ADR-006 §5, CA-12.3) : produit des bornes, `min × min` et
 * `max × max`, le central étant le produit des centraux.
 *
 * La biomasse s'arrondit au gramme, une fois. La valeur est un montant en unités mineures (R1) : grammes ×
 * prix du kilo / 1 000, exact en entiers jusqu'au seul arrondi, le demi s'éloignant de zéro (ADR-006 §4).
 */
public object StandingStock {
    public fun biomassG(
        fish: Estimate,
        weight: WeightEstimate,
    ): Estimate =
        Estimate(
            value = (fish.value * weight.centralG).roundToLong(),
            low = (fish.low * weight.lowG).roundToLong(),
            high = (fish.high * weight.highG).roundToLong(),
        )

    public fun value(
        biomassG: Estimate,
        pricePerKg: Money,
    ): MoneyEstimate {
        require(!pricePerKg.isNegative && biomassG.low >= 0) { "prix et biomasse positifs ou nuls attendus" }
        val minor = { grams: Long -> roundedRatio(timesExact(grams, pricePerKg.minor), GRAMS_PER_KG) }
        return MoneyEstimate(pricePerKg.currency, Estimate(minor(biomassG.value), minor(biomassG.low), minor(biomassG.high)))
    }

    /** n / d arrondi à l'entier le plus proche, le demi vers le haut, pour n ≥ 0 et d > 0. */
    private fun roundedRatio(
        n: Long,
        d: Long,
    ): Long {
        val rest = n % d
        return n / d + if (rest >= d - rest) 1 else 0
    }

    private fun timesExact(
        a: Long,
        b: Long,
    ): Long {
        val product = a * b
        if (a != 0L && product / a != b) throw ArithmeticException("dépassement : $a × $b")
        return product
    }
}
