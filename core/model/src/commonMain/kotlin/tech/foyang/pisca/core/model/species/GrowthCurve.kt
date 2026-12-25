package tech.foyang.pisca.core.model.species

/** Une courbe de croissance du pack (`growth.curves.<id>`), points rangés par jour croissant. */
public data class GrowthCurve(
    val id: String,
    val points: List<CurvePoint>,
) {
    init {
        require(points.size >= 2) { "courbe $id : au moins deux points" }
        require(points.zipWithNext().all { (a, b) -> b.day > a.day && b.grams > a.grams }) { "courbe $id : jours et poids croissants" }
    }
}
