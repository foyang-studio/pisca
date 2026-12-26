package tech.foyang.pisca.core.domain.engine.meal

/**
 * La place d'un repas dans le plan de son jour : le [rank]-ième, à partir de 1, sur [of]. Elle s'enregistre avec le
 * repas : un jour où un repas n'a pas été saisi, elle ne se retrouve plus d'après les heures (CA-20b.3).
 */
public data class MealSlot(
    val rank: Int,
    val of: Int,
) {
    init {
        require(rank in 1..of) { "un rang entre 1 et $of attendu : $rank" }
    }
}
