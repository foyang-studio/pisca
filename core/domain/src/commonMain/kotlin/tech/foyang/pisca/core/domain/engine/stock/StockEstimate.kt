package tech.foyang.pisca.core.domain.engine.stock

import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis

/**
 * L'effectif estimé d'un bac, sa base, les jours écoulés depuis le dernier comptage ou
 * la dernière déclaration, et ses signaux.
 */
public data class StockEstimate(
    val fish: Estimate,
    val basis: EstimateBasis,
    val daysSinceCount: Int,
    val signals: Set<StockSignal> = emptySet(),
)
