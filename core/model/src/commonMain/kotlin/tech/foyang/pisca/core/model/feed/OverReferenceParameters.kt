package tech.foyang.pisca.core.model.feed

import tech.foyang.pisca.core.model.ExactDecimal

/** Les seuils de la règle A11 (CA-20b.4) : dépassement de la référence en %, jours de suite, fenêtre de l'écart affiché. */
public data class OverReferenceParameters(
    val overReferencePct: ExactDecimal,
    val consecutiveDays: Int,
    val windowDays: Int,
) {
    init {
        require(!overReferencePct.isNegative && consecutiveDays > 0 && windowDays >= consecutiveDays) {
            "A11 : seuil positif ou nul, jours positifs et fenêtre au moins aussi longue attendus"
        }
    }
}
