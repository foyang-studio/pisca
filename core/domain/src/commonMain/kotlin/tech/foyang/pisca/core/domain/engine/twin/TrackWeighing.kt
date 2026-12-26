package tech.foyang.pisca.core.domain.engine.twin

/** Une pesée sur la courbe ; [toCheck] marque une pesée incohérente (PRD §4), enregistrée mais signalée. */
public data class TrackWeighing(
    val day: Int,
    val grams: Long,
    val toCheck: Boolean,
)
