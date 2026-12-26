package tech.foyang.pisca.core.model.species

/** Un point d'une courbe de croissance : le poids moyen en grammes au jour [day] du cycle. */
public data class CurvePoint(
    val day: Int,
    val grams: Double,
)
