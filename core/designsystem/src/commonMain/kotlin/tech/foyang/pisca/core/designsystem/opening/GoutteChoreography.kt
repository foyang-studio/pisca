package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.motion.SpringEasing
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Silures
import kotlin.math.PI

/**
 * La chorégraphie du concept A « Goutte » (identite.md §5.3, ADR-004), en parts du temps joué : chaque valeur
 * est une fonction pure de `u` ∈ [0, 1]. La référence jouable est docs/02-design/identite/splash.js ; les
 * repères ci-dessous en sont la transcription.
 *
 * @param spanMillis le temps qui reste au concept après le relais du splash système.
 * @param short la version courte : l'icône monte, le logotype et le nom arrivent ensemble.
 * @param dotIndex la place du i dans le logotype : la goutte s'y pose, ses voisines accusent l'impact.
 * @param letterCount le nombre de lettres du logotype.
 */
internal class GoutteChoreography(
    spanMillis: Long,
    private val short: Boolean,
    dotIndex: Int,
    letterCount: Int,
) {
    /** Le logotype, lettre à lettre, puis le nom de la ferme et la version. */
    val wordmark = WordmarkChoreography(spanMillis.coerceAtLeast(1).toFloat(), short, dotIndex, letterCount)

    /** Le fond s'éclaire d'un halo d'eau. */
    fun glow(u: Float): Float = if (short) Easings.slowEffects(u) else Easings.slowEffects(seg(u, 0f, Goutte.GLOW_END))

    /** L'intensité des caustiques. */
    fun caustics(u: Float): Float =
        if (short) {
            Goutte.CAUSTICS_SHORT * u
        } else {
            Goutte.CAUSTICS_LONG *
                Easings.slowEffects(seg(u, 0f, Goutte.CAUSTICS_END))
        }

    /** L'intensité des bulles (version longue seulement). */
    fun bubbles(u: Float): Float = if (short) 0f else seg(u, Goutte.BUBBLES_START, Goutte.BUBBLES_END)

    /** Les ondes qui partent de l'icône : part parcourue de chacune, nulle avant son départ. */
    fun rings(u: Float): List<Float> =
        if (short) {
            emptyList()
        } else {
            List(Goutte.RING_COUNT) { i -> i * Goutte.RING_STAGGER }.map {
                seg(
                    u,
                    it,
                    it + Goutte.RING_LENGTH,
                )
            }
        }

    /** Le trajet de l'icône, du centre à sa place au-dessus du logotype. */
    fun mark(u: Float): Float =
        if (short) {
            Easings.standardFastSpatial(
                seg(u, 0f, Goutte.SHORT_MARK_END),
            )
        } else {
            Easings.defaultSpatial(seg(u, Goutte.MARK_START, Goutte.MARK_END))
        }

    /** La chute de la goutte, de 0 (hors de l'écran) à 1 (posée) ; la gravité, pas une courbe d'interface. */
    fun fall(u: Float): Float = if (short) 1f else seg(u, Goutte.FALL_START, Goutte.LAND)

    /** L'opacité de la goutte (la version courte la fait paraître sur place). */
    fun dropAlpha(u: Float): Float = if (short) seg(u, Goutte.SHORT_DROP_START, Goutte.SHORT_DROP_END) else 1f

    /** La présence des silures : ils entrent avec les premières ondes. */
    fun silures(u: Float): Float = seg(u, 0f, if (short) Silures.ENTER_SHORT else Silures.ENTER)

    /** Leur fuite : à l'impact de la goutte, ou, en version courte, quand elle se pose. */
    fun scatter(u: Float): Float =
        if (short) seg(u, Silures.SCATTER_START_SHORT, 1f) * Silures.SCATTER_SHORT else seg(u, Silures.SCATTER_START, 1f)

    /** L'instant de leur nage au relais : la version courte les prend en route. */
    val siluresStartMillis: Int = if (short) Silures.CLOCK_START_SHORT_MS else Silures.CLOCK_START_MS

    /** Après l'impact : part écoulée de l'écrasement, de l'onde elliptique et de l'éclat. */
    fun impact(u: Float): Float = if (short || u < Goutte.LAND) 0f else seg(u, Goutte.LAND, 1f)

    internal companion object {
        const val TAU: Float = (2 * PI).toFloat()
        const val HALF: Float = 0.5f

        /** La part [u] du segment [a, b] : 0 avant, 1 après. */
        fun seg(
            u: Float,
            a: Float,
            b: Float,
        ): Float =
            when {
                b <= a -> if (u >= b) 1f else 0f
                else -> ((u - a) / (b - a)).coerceIn(0f, 1f)
            }

        fun lerp(
            a: Float,
            b: Float,
            p: Float,
        ): Float = a + (b - a) * p
    }
}

/** Les ressorts du splash, lus comme des courbes (mouvement.md). */
internal object Easings {
    val fastSpatial = SpringEasing(MotionTokens.Expressive.fastSpatial)
    val defaultSpatial = SpringEasing(MotionTokens.Expressive.defaultSpatial)
    val defaultEffects = SpringEasing(MotionTokens.Expressive.defaultEffects)
    val slowEffects = SpringEasing(MotionTokens.Expressive.slowEffects)
    val standardFastSpatial = SpringEasing(MotionTokens.Standard.fastSpatial)
    val standardDefaultSpatial = SpringEasing(MotionTokens.Standard.defaultSpatial)
}
