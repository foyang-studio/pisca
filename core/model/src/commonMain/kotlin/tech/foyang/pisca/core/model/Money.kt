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

    public operator fun unaryMinus(): Money = copy(minor = -minor)

    public operator fun plus(other: Money): Money = copy(minor = minor + sameCurrency(other).minor)

    public operator fun minus(other: Money): Money = copy(minor = minor - sameCurrency(other).minor)

    private fun sameCurrency(other: Money): Money {
        require(currency == other.currency) { "devises différentes : ${currency.code} et ${other.currency.code}" }
        return other
    }
}
