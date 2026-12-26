package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import kotlin.math.roundToLong

/**
 * Le poids moyen estimé d'un poisson, en grammes, avec sa fourchette (ADR-006 §5). Les bornes restent exactes
 * pour le produit avec l'effectif ; [grams] les arrondit au gramme pour l'affichage.
 */
public data class WeightEstimate(
    val centralG: Double,
    val lowG: Double,
    val highG: Double,
    val basis: EstimateBasis,
    val signals: Set<WeightSignal> = emptySet(),
) {
    init {
        require(lowG in 0.0..centralG && centralG <= highG) { "fourchette de poids incohérente : $lowG ≤ $centralG ≤ $highG" }
    }

    public val grams: Estimate get() = Estimate(centralG.roundToLong(), lowG.roundToLong(), highG.roundToLong())
}
