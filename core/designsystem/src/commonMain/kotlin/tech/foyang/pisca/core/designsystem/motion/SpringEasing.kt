package tech.foyang.pisca.core.designsystem.motion

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Un ressort lu comme une courbe sur [0, 1] : sa réponse indicielle (masse 1, comme Compose), parcourue
 * jusqu'à ce qu'il se pose. Sert aux séquences pilotées par une horloge externe, comme l'écran
 * d'ouverture (ADR-004), où chaque image est une fonction du temps et non une animation lancée.
 */
internal class SpringEasing(
    private val token: SpringToken,
) {
    private val omega = sqrt(token.stiffness.toDouble())
    private val zeta = token.dampingRatio.toDouble()

    /** Durée du ressort jusqu'à ce qu'il reste à 0,2 % de sa cible, en millisecondes. */
    val settleMillis: Double by lazy {
        var settle = STEP
        var t = 0.0
        while (t < HORIZON) {
            if (abs(1 - response(t)) > TOLERANCE) settle = t
            t += STEP
        }
        settle * MILLIS
    }

    /** La position du ressort à la part [progress] de sa durée, de 0 à 1 (le rebond peut dépasser 1). */
    operator fun invoke(progress: Float): Float =
        when {
            progress <= 0f -> 0f
            progress >= 1f -> 1f
            else -> response(progress * settleMillis / MILLIS).toFloat()
        }

    private fun response(t: Double): Double =
        if (zeta < 1) {
            val damped = omega * sqrt(1 - zeta * zeta)
            1 - exp(-zeta * omega * t) * (cos(damped * t) + (zeta * omega / damped) * sin(damped * t))
        } else {
            1 - exp(-omega * t) * (1 + omega * t)
        }

    private companion object {
        const val STEP = 0.001
        const val HORIZON = 3.0
        const val TOLERANCE = 0.002
        const val MILLIS = 1000.0
    }
}
