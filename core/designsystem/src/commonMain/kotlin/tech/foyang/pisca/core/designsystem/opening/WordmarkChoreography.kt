package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.HALF
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.TAU
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.seg
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Le texte de l'ouverture « Goutte » : les lettres montent l'une après l'autre, celles qui entourent le i
 * plongent à l'impact de la goutte, puis le nom de la ferme et la version arrivent. Fonctions pures de `u`.
 *
 * @param span le temps joué, en millisecondes, qui convertit les durées des tokens en parts de `u`.
 */
internal class WordmarkChoreography(
    private val span: Float,
    private val short: Boolean,
    private val dotIndex: Int,
    private val letterCount: Int,
) {
    /** L'opacité de la lettre [j]. */
    fun letterAlpha(
        u: Float,
        j: Int,
    ): Float = Easings.defaultEffects(letterProgress(u, j))

    /** Le décalage vertical de la lettre [j], en part de la montée du splash (`rise`). */
    fun letterOffset(
        u: Float,
        j: Int,
    ): Float = (1 - Easings.fastSpatial(letterProgress(u, j))) + dip(u, j)

    /** Le nom de la ferme et la version : opacité. */
    fun detailsAlpha(u: Float): Float = Easings.defaultEffects(detailsProgress(u))

    /** Le nom de la ferme et la version : décalage vertical, en part de la montée du splash. */
    fun detailsOffset(u: Float): Float = (1 - Easings.standardDefaultSpatial(detailsProgress(u))) * Goutte.DETAILS_RISE

    private fun letterProgress(
        u: Float,
        j: Int,
    ): Float {
        val start = if (short) Goutte.SHORT_LETTERS else Goutte.LETTERS
        val stagger = if (short) 0f else MotionTokens.Splash.LETTER_STAGGER_MS / span
        val duration = Easings.fastSpatial.settleMillis.toFloat() / span
        val total = stagger * (letterCount - 1) + duration
        val fit = min(1f, (1 - start) / total.coerceAtLeast(EPSILON))
        return seg(u, start + stagger * j * fit, start + (stagger * j + duration) * fit)
    }

    private fun dip(
        u: Float,
        j: Int,
    ): Float {
        val q = if (short) 0f else seg(u, Goutte.LAND, min(1f, Goutte.LAND + Goutte.DIP_LENGTH))
        return if (q <= 0f || q >= 1f) 0f else Goutte.DIP_DEPTH * sin(q * TAU) * (1 - q) / (1 + abs(j - dotIndex))
    }

    private fun detailsProgress(u: Float): Float {
        val start =
            if (short) {
                Goutte.SHORT_DETAILS
            } else {
                min(
                    Goutte.DETAILS_LATEST,
                    Goutte.LETTERS + MotionTokens.Splash.SIGNATURE_DELAY_MS / span,
                )
            }
        val length = Easings.defaultEffects.settleMillis.toFloat() / span * (if (short) HALF else 1f)
        return seg(u, start, min(1f, start + length))
    }

    private companion object {
        const val EPSILON = 1e-6f
    }
}
