package tech.foyang.pisca.core.model.species

/**
 * Une ligne de la table de terrain (`feedingTable`, Oladele) : classe de poids `fromG ≤ W < toG`, fourchette de
 * ration en % de la biomasse par jour, et granulé à afficher tel quel (une taille ou une plage, « 0.9-1.3 »).
 */
public data class FeedingRow(
    val fromG: Double,
    val toG: Double,
    val pctMin: Double,
    val pctMax: Double,
    val pelletMm: String,
)
