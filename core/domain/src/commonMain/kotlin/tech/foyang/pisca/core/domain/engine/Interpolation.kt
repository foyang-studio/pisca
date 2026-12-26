package tech.foyang.pisca.core.domain.engine

/**
 * Interpolation linéaire par morceaux sur des abscisses croissantes. Hors des bornes, la valeur du bord
 * (ADR-012 : « hors bornes, la valeur du bord »).
 */
internal fun interpolate(
    xs: List<Double>,
    ys: List<Double>,
    x: Double,
): Double {
    require(xs.size == ys.size && xs.isNotEmpty()) { "interpolation : abscisses et ordonnées de même taille" }
    return when {
        x <= xs.first() -> {
            ys.first()
        }

        x >= xs.last() -> {
            ys.last()
        }

        else -> {
            val upper = xs.indexOfFirst { it > x }
            val lower = upper - 1
            ys[lower] + (x - xs[lower]) / (xs[upper] - xs[lower]) * (ys[upper] - ys[lower])
        }
    }
}

/** Le milieu de deux valeurs : milieu d'une classe de poids, milieu d'une fourchette de ration. */
internal fun midpoint(
    a: Double,
    b: Double,
): Double = (a + b) / 2
