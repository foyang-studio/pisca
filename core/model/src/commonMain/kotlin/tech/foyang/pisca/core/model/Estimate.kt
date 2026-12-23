package tech.foyang.pisca.core.model

/**
 * Une estimation honnête : la valeur centrale et sa fourchette (composants.md §2). Les bornes sont des
 * entiers dans l'unité de la grandeur (poissons, grammes, unités mineures d'un montant).
 */
public data class Estimate(
    val value: Long,
    val low: Long,
    val high: Long,
) {
    init {
        require(low <= value && value <= high) { "fourchette incohérente : $low ≤ $value ≤ $high attendu" }
    }

    /** Une fourchette de largeur nulle s'affiche comme un chiffre simple. */
    public val isExact: Boolean get() = low == high

    public companion object {
        public fun exact(value: Long): Estimate = Estimate(value, value, value)
    }
}
