package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline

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
