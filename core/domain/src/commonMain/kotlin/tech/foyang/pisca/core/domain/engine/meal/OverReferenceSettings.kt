package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.model.ExactDecimal

/**
 * La règle A11 réglée par l'éleveur, bac par bac (CA-29.6). `null` garde la valeur proposée par le pack ; [enabled] à
 * faux coupe la carte.
 */
public data class OverReferenceSettings(
    val enabled: Boolean = true,
    val overReferencePct: ExactDecimal? = null,
    val consecutiveDays: Int? = null,
) {
    init {
        require(overReferencePct?.isNegative != true) { "A11 : seuil négatif" }
        require(consecutiveDays == null || consecutiveDays > 0) { "A11 : un jour au moins attendu" }
    }
}
