package tech.foyang.pisca.core.domain.engine.growth

import tech.foyang.pisca.core.model.species.GrowthCurve
import kotlin.math.exp
import kotlin.math.ln

/**
 * Le modèle de croissance (G3) : une courbe du pack, interpolée entre ses points au taux de croissance
 * spécifique constant, `W(t) = W1·exp(SGR·(t − t1)/100)` (`growth.interpolation`), et décalée dans le temps par
 * la dernière pesée (`growth.recalibration` : la pesée remplace W(t), la suite de la courbe se décale).
 *
 * Les jours sont des jours du cycle, comptés depuis la mise en charge. Hors de la courbe (avant son premier
 * point ou après son dernier, en jours comme en poids), le modèle rend `null` : il n'extrapole pas.
 */
public class GrowthModel private constructor(
    private val curve: GrowthCurve,
    /** Avance de la bande sur la courbe, en jours : positive quand les poissons sont en avance. */
    public val shiftDays: Double,
) {
    public constructor(curve: GrowthCurve) : this(curve, 0.0)

    /** Le poids moyen attendu au jour [day] du cycle. */
    public fun weightAt(day: Double): Double? = curveWeight(day + shiftDays)

    /** Le jour du cycle où le poids moyen atteint [weightG]. */
    public fun dayFor(weightG: Double): Double? = curveDay(weightG)?.let { it - shiftDays }

    /**
     * Le modèle recalé sur une pesée de [weightG] grammes au jour [day] : la suite part de la pesée. `null` si
     * le poids pesé est hors de la courbe.
     */
    public fun recalibrate(
        day: Double,
        weightG: Double,
    ): GrowthModel? = curveDay(weightG)?.let { GrowthModel(curve, it - day) }

    // Sur un point de la courbe, sa valeur telle quelle : l'exponentielle y ajouterait une erreur d'arrondi.
    private fun curveWeight(day: Double): Double? {
        val points = curve.points
        val exact = points.firstOrNull { it.day.toDouble() == day }
        return when {
            day < points.first().day || day > points.last().day -> {
                null
            }

            exact != null -> {
                exact.grams
            }

            else -> {
                val (a, b) = points.zipWithNext().first { (_, b) -> day <= b.day }
                a.grams * exp(ln(b.grams / a.grams) * (day - a.day) / (b.day - a.day).toDouble())
            }
        }
    }

    private fun curveDay(weightG: Double): Double? {
        val points = curve.points
        val exact = points.firstOrNull { it.grams == weightG }
        return when {
            weightG < points.first().grams || weightG > points.last().grams -> {
                null
            }

            exact != null -> {
                exact.day.toDouble()
            }

            else -> {
                val (a, b) = points.zipWithNext().first { (_, b) -> weightG <= b.grams }
                a.day + (b.day - a.day) * ln(weightG / a.grams) / ln(b.grams / a.grams)
            }
        }
    }
}
