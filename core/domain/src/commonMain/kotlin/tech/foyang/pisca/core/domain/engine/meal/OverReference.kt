package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.Money

/**
 * La règle A11 lue sur un bac (CA-20b.4) : l'écart des jours saisis de la fenêtre qui finit le [until], le nombre de
 * jours de suite au-dessus du seuil, et si la carte se déclenche. Elle n'empêche jamais de nourrir.
 */
public data class OverReference(
    val until: LocalDate,
    val givenG: Long,
    val referenceG: Long,
    val consecutiveDays: Int,
    val triggered: Boolean,
    /** L'aliment donné au-delà de la référence, en argent ; zéro si le bac a mangé moins. */
    val stake: Money,
) {
    /** L'écart affiché, négatif si le bac a mangé moins que la référence. */
    public val gapG: Long get() = givenG - referenceG
}
