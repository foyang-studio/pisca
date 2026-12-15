package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline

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

/** Code ISO 4217 en trois lettres capitales. Le nombre de décimales vient du pack pays (`currency.minorUnits`). */
@JvmInline
public value class CurrencyCode private constructor(
    public val code: String,
) {
    public companion object {
        /** Franc CFA d'Afrique centrale (Cameroun, CEMAC). */
        public val XAF: CurrencyCode = CurrencyCode("XAF")

        public fun of(code: String): CurrencyCode {
            require(code.length == ISO_LENGTH && code.all { it in 'A'..'Z' }) { "code ISO 4217 invalide : $code" }
            return CurrencyCode(code)
        }

        private const val ISO_LENGTH = 3
    }
}
