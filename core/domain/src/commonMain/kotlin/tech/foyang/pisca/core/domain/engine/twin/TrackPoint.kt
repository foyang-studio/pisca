package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.Estimate

/** Un point de la courbe prévue : le jour du cycle et le poids moyen prévu, avec sa bande. */
public data class TrackPoint(
    val day: Int,
    val grams: Estimate,
)
