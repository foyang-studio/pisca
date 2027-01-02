package tech.foyang.pisca.core.designsystem.motion

import tech.foyang.pisca.core.designsystem.tokens.MotionTokens

/** Les attentes qui ne sont pas des animations, en millisecondes. */
public object PiscaWaits {
    /** Le temps laissé à « Annuler » après un geste (CA-21.3). */
    public const val UNDO: Long = MotionTokens.Waits.UNDO_MS.toLong()

    /** Entre deux relectures d'un écran dont l'heure compte. */
    public const val REFRESH: Long = MotionTokens.Waits.REFRESH_MS.toLong()
}
