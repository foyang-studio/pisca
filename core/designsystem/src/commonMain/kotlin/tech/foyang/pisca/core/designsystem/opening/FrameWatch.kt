package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte

/**
 * Ce que l'ouverture abandonne sur un appareil trop lent (identite.md §5.5, ADR-016) : les caustiques d'abord, qui
 * coûtent le plus, puis les silures. Rien ne revient ensuite.
 *
 * Une image est perdue quand elle arrive au-delà du budget. Une image figée ([Goutte.FROZEN_FRAME_MS]) fait passer à
 * l'étape suivante à elle seule : à deux secondes par image, en compter plusieurs prendrait toute l'ouverture.
 */
internal class FrameWatch {
    private var lastFrameMillis: Long? = null
    private var slowFrames = 0
    private var siluresLeaveAt: Long? = null

    /** Les caustiques sont éteintes. */
    var causticsDropped: Boolean = false
        private set

    /** Compte l'image de l'instant [timeMillis] ; l'écart avec la précédente dit si elle a été perdue. */
    fun watch(timeMillis: Long) {
        val gap = timeMillis - (lastFrameMillis ?: timeMillis)
        lastFrameMillis = timeMillis
        if (siluresLeaveAt != null || gap <= Goutte.CAUSTICS_FRAME_BUDGET_MS) return
        slowFrames++
        val frozen = gap >= Goutte.FROZEN_FRAME_MS
        if (!causticsDropped) {
            if (frozen || slowFrames >= Goutte.CAUSTICS_DROPPED_FRAMES) {
                causticsDropped = true
                slowFrames = 0
            }
        } else if (frozen || slowFrames >= Goutte.SILURES_DROPPED_FRAMES) {
            siluresLeaveAt = timeMillis
        }
    }

    /** La part de présence laissée aux silures à [timeMillis] : 1 tant que l'appareil suit, puis un fondu jusqu'à 0. */
    fun siluresPresence(timeMillis: Long): Float {
        val leaveAt = siluresLeaveAt ?: return 1f
        return (1f - (timeMillis - leaveAt).toFloat() / Goutte.SILURES_LEAVE_MS).coerceIn(0f, 1f)
    }
}
