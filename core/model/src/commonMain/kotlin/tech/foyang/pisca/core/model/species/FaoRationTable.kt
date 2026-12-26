package tech.foyang.pisca.core.model.species

/**
 * La table FAO de la ration (`ration.faoTable`) : pourcentage de la biomasse par jour, une ligne par
 * température, une colonne par point d'appui de poids (milieu de classe). [lowestWeightG] est le bas de la
 * première classe : en dessous, le poids est hors table.
 */
public data class FaoRationTable(
    val weightAnchorsG: List<Double>,
    val temperaturesC: List<Double>,
    val pct: List<List<Double>>,
    val lowestWeightG: Double,
) {
    init {
        require(weightAnchorsG.size >= 2 && temperaturesC.size >= 2) { "table FAO : au moins deux points d'appui par axe" }
        require(weightAnchorsG.isStrictlyIncreasing() && temperaturesC.isStrictlyIncreasing()) {
            "table FAO : axes strictement croissants attendus (l'interpolation suppose l'ordre)"
        }
        require(pct.size == temperaturesC.size && pct.all { it.size == weightAnchorsG.size }) { "table FAO : dimensions incohérentes" }
    }
}

/** Vrai si chaque valeur dépasse la précédente. */
internal fun List<Double>.isStrictlyIncreasing(): Boolean = zipWithNext().all { (a, b) -> b > a }
