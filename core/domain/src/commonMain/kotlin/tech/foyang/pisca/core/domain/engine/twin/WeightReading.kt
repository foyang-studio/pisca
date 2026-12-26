package tech.foyang.pisca.core.domain.engine.twin

/** Un poids moyen lu sur la courbe tenue ([HeldCurve]), avec ce qu'il signale : jamais `null`, jamais d'exception. */
public data class WeightReading(
    val grams: Double,
    val signals: Set<WeightSignal>,
)
