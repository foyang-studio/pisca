package tech.foyang.pisca.core.model

/**
 * Un montant : un entier d'unités mineures et sa devise ISO 4217 (règle R1). Jamais de virgule
 * flottante. Le franc CFA (XAF) n'a pas de décimale : 194 000 F s'écrit `Money(194_000, CurrencyCode.XAF)`.
 */
public data class Money(
    val minor: Long,
    val currency: CurrencyCode,
) {
    public val isNegative: Boolean get() = minor < 0

    /** Un débordement de `Long` lève une [ArithmeticException] : un montant faux ne passe jamais en silence. */
    public operator fun unaryMinus(): Money {
        if (minor == Long.MIN_VALUE) throw ArithmeticException("débordement : -$minor")
        return copy(minor = -minor)
    }

    public operator fun plus(other: Money): Money = copy(minor = exactSum(minor, sameCurrency(other).minor))

    public operator fun minus(other: Money): Money = this + -sameCurrency(other)

    private fun exactSum(
        a: Long,
        b: Long,
    ): Long {
        val sum = a + b
        // Deux termes de même signe et une somme de signe contraire : le Long a débordé.
        if ((a xor sum) and (b xor sum) < 0) throw ArithmeticException("débordement : $a + $b")
        return sum
    }

    private fun sameCurrency(other: Money): Money {
        require(currency == other.currency) { "devises différentes : ${currency.code} et ${other.currency.code}" }
        return other
    }
}
