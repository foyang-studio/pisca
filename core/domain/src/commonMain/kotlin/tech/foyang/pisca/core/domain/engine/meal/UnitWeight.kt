package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime

/**
 * L'événement « poids de l'unité » (ADR-006 §4) : [fullG] grammes pour une unité [unitId] pleine, à partir de
 * [effectiveFrom]. [feedId] le réserve à un aliment ; `null` vaut pour tous. [appliesToPast] : l'éleveur a accepté de
 * l'appliquer aussi aux repas d'avant.
 */
public data class UnitWeight(
    val unitId: String,
    val fullG: Long,
    val effectiveFrom: LocalDateTime,
    val feedId: String? = null,
    val appliesToPast: Boolean = false,
) {
    init {
        require(fullG > 0) { "poids d'unité positif attendu : $fullG" }
    }
}
