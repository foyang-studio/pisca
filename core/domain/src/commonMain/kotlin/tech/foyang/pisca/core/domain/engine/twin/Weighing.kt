package tech.foyang.pisca.core.domain.engine.twin

/**
 * Une pesée d'un lot au jour [day] du cycle (jour 0 : la mise en charge) : le poids moyen [meanG] et, quand on les
 * a, les poids individuels [individualsG]. Un poids moyen estimé à la reprise est une pesée sans poids individuels.
 */
public data class Weighing(
    val day: Int,
    val meanG: Double,
    val individualsG: List<Double> = emptyList(),
) {
    init {
        require(day >= 0) { "jour du cycle négatif : $day" }
        require(meanG > 0 && individualsG.all { it > 0 }) { "poids positifs attendus" }
    }

    public companion object {
        /** La pesée d'un échantillon : la moyenne de ses poids, et les poids eux-mêmes pour la dispersion. */
        public fun ofSample(
            day: Int,
            gramsEach: List<Double>,
        ): Weighing {
            require(gramsEach.isNotEmpty()) { "échantillon vide" }
            return Weighing(day, gramsEach.average(), gramsEach)
        }
    }
}
