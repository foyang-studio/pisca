package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Offset

/**
 * L'anatomie d'un silure vu du dessus, pour un corps de longueur 1 (ADR-016) : la tête en 0, la queue vers les x négatifs.
 * Transcription de `docs/02-design/directions/vivier/silures.js`.
 */
internal object SilureShape {
    /** Demi-largeur du corps le long de l'échine : large à la tête, fine à la queue. */
    private val along = floatArrayOf(0f, 0.04f, 0.12f, 0.2f, 0.3f, 0.5f, 0.75f, 0.92f, 1f)
    private val halfWidths = floatArrayOf(0.05f, 0.082f, 0.102f, 0.098f, 0.082f, 0.062f, 0.036f, 0.016f, 0.01f)

    /** Les barbillons, de chaque côté : longueur, puis écart. */
    val barbelLengths: FloatArray = floatArrayOf(0.2f, 0.17f, 0.11f)
    val barbelSpreads: FloatArray = floatArrayOf(0.17f, 0.07f, 0.12f)

    /** La demi-largeur du corps à la part [s] de sa longueur. */
    fun halfWidth(s: Float): Float {
        val next = along.indexOfFirst { s <= it }.coerceAtLeast(1)
        val from = along[next - 1]
        return GoutteChoreography.lerp(halfWidths[next - 1], halfWidths[next], (s - from) / (along[next] - from))
    }
}

/**
 * Un silure de la scène.
 *
 * @property at sa place au départ, en parts de la largeur et de la hauteur de l'écran.
 * @property heading son cap, en radians.
 * @property length sa longueur, et [speed] sa vitesse par seconde, en parts de la largeur.
 * @property depth sa proximité de la surface, de 0 à 1 : plus il est profond, plus il est pâle.
 */
internal class SilureStart(
    val at: Offset,
    val heading: Float,
    val length: Float,
    val speed: Float,
    val depth: Float,
    val phase: Float,
) {
    companion object {
        /** Cinq silures qui entrent par les bords. Leur nombre est un décor : il ne dit rien d'un effectif. */
        val scene: List<SilureStart> =
            listOf(
                SilureStart(at = Offset(-0.12f, 0.17f), heading = 0.42f, length = 0.50f, speed = 0.17f, depth = 1f, phase = 0f),
                SilureStart(at = Offset(1.10f, 0.30f), heading = 2.75f, length = 0.34f, speed = 0.15f, depth = 0.75f, phase = 2.1f),
                SilureStart(at = Offset(0.98f, 0.86f), heading = -2.55f, length = 0.54f, speed = 0.14f, depth = 1f, phase = 4.0f),
                SilureStart(at = Offset(-0.06f, 0.74f), heading = -0.18f, length = 0.38f, speed = 0.16f, depth = 0.8f, phase = 1.2f),
                SilureStart(at = Offset(0.45f, 1.08f), heading = -1.25f, length = 0.28f, speed = 0.13f, depth = 0.6f, phase = 5.2f),
            )
    }
}
