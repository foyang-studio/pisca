package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.Dp
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Le mouvement de Pisca, et le seul endroit qui décide de sa version réduite (mouvement.md §2) :
 * - les ressorts spatiaux passent au schéma standard, sans rebond ;
 * - les fondus (ressorts d'effets) restent : ils ne déplacent rien ;
 * - les animations d'ambiance et de célébration sont coupées ([decorative] faux) ;
 * - l'élément apparaît en place ([rise] nul) ;
 * - les retours haptiques restent, car ils ne sont pas visuels.
 */
@Immutable
public class PiscaMotion internal constructor(
    /** Vrai si le système ou l'interrupteur de l'app demande moins d'animations. */
    public val reduced: Boolean,
) {
    public fun <T> fastSpatial(): FiniteAnimationSpec<T> = spatial(MotionTokens.Expressive.fastSpatial, MotionTokens.Standard.fastSpatial)

    public fun <T> defaultSpatial(): FiniteAnimationSpec<T> =
        spatial(MotionTokens.Expressive.defaultSpatial, MotionTokens.Standard.defaultSpatial)

    public fun <T> slowSpatial(): FiniteAnimationSpec<T> = spatial(MotionTokens.Expressive.slowSpatial, MotionTokens.Standard.slowSpatial)

    /**
     * Un changement de forme (pilule → carré, + → ×) : le ressort `fastSpatial`, ou rien en mouvement réduit,
     * où la forme prend sa valeur finale d'un coup (mouvement.md §4, M1 et M4).
     */
    public fun <T> morph(): FiniteAnimationSpec<T> = if (reduced) snap() else fastSpatial()

    /** Le retard de l'élément [index] d'une cascade : nul en mouvement réduit et au-delà de [staggerMaxItems]. */
    public fun staggerDelayMillis(index: Int): Long = if (reduced) 0L else (index.coerceIn(0, staggerMaxItems - 1) * staggerMillis).toLong()

    public fun <T> fastEffects(): FiniteAnimationSpec<T> = MotionTokens.Expressive.fastEffects.spec()

    public fun <T> defaultEffects(): FiniteAnimationSpec<T> = MotionTokens.Expressive.defaultEffects.spec()

    public fun <T> slowEffects(): FiniteAnimationSpec<T> = MotionTokens.Expressive.slowEffects.spec()

    /** Ambiance et célébration : coupées en mouvement réduit, remplacées par leur état final. */
    public val decorative: Boolean get() = !reduced

    /**
     * L'animation d'ambiance, pour la part [part] qui reste à jouer : `ambientLoops` boucles en tout, puis l'arrêt. À ne lancer
     * que si [decorative] est vrai.
     */
    internal fun ambient(part: Float): FiniteAnimationSpec<Float> =
        tween((MotionTokens.Choreography.AMBIENT_LOOPS * MotionTokens.Choreography.AMBIENT_LOOP_MS * part).toInt(), easing = EaseInOutSine)

    /** Montée d'un élément qui entre ; nulle en mouvement réduit. */
    public val rise: Dp get() = if (reduced) PiscaSpacing.space0 else MotionTokens.Choreography.rise

    public val staggerMillis: Int get() = MotionTokens.Choreography.STAGGER_MS
    public val staggerMaxItems: Int get() = MotionTokens.Choreography.STAGGER_MAX_ITEMS
    public val countMaxMillis: Int get() = MotionTokens.Choreography.COUNT_MAX_MS
    public val celebrationMaxMillis: Int get() = MotionTokens.Choreography.CELEBRATION_MAX_MS
    public val skeletonDelayMillis: Int get() = MotionTokens.Choreography.SKELETON_DELAY_MS
    public val pressScale: Float get() = MotionTokens.Choreography.PRESS_SCALE

    /** Durée de la puce de variation sous un montant (« −1 450 F »), puis elle s'efface. */
    public val changeChipHoldMillis: Int get() = MotionTokens.Choreography.CHANGE_CHIP_HOLD_MS
    public val backScaleMin: Float get() = MotionTokens.Choreography.BACK_SCALE_MIN

    public val hapticConfirm: HapticFeedbackType get() = MotionTokens.Haptics.confirm.type
    public val hapticReject: HapticFeedbackType get() = MotionTokens.Haptics.reject.type
    public val hapticTick: HapticFeedbackType get() = MotionTokens.Haptics.tick.type
    public val hapticLongPress: HapticFeedbackType get() = MotionTokens.Haptics.longPress.type

    /** Le même mouvement pour les composants Material : leurs animations suivent nos tokens. */
    internal val motionScheme: MotionScheme =
        object : MotionScheme {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = defaultSpatial()

            override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = fastSpatial()

            override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = slowSpatial()

            override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = defaultEffects()

            override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = fastEffects()

            override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = slowEffects()
        }

    private fun <T> spatial(
        expressive: SpringToken,
        standard: SpringToken,
    ): FiniteAnimationSpec<T> = if (reduced) standard.spec() else expressive.spec()

    override fun equals(other: Any?): Boolean = other is PiscaMotion && other.reduced == reduced

    override fun hashCode(): Int = reduced.hashCode()
}
