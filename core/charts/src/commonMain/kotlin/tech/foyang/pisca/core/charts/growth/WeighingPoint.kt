package tech.foyang.pisca.core.charts.growth

/**
 * Une pesée réelle : le poids moyen mesuré au jour [day], en grammes. [toCheck] marque une pesée incohérente
 * (poids moyen ×3 en une semaine, PRD §4) : enregistrée, elle est signalée sur la courbe.
 */
public data class WeighingPoint(
    val day: Int,
    val grams: Long,
    val toCheck: Boolean = false,
)
