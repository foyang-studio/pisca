package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Choreography

/**
 * L'animation d'ambiance, pour la part [part] qui reste à jouer : `ambientLoops` boucles en tout, puis l'arrêt (mouvement.md §1).
 * À ne lancer que si [PiscaMotion.decorative] est vrai.
 */
internal fun ambientMotion(part: Float): FiniteAnimationSpec<Float> =
    tween((Choreography.AMBIENT_LOOPS * Choreography.AMBIENT_LOOP_MS * part).toInt(), easing = EaseInOutSine)
