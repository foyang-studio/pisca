package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte

/**
 * Ce que l'ouverture abandonne sur un appareil trop lent (identite.md §5.5, ADR-016) : les caustiques d'abord, qui
 * coûtent le plus, puis les silures. Rien ne revient ensuite.
 *
 * Une image est perdue quand elle arrive au-delà du budget. La première ne compte pas : au démarrage à froid, un bon
 * téléphone y passe près d'une demi-seconde. Une image figée ([Goutte.FROZEN_FRAME_MS]) suffit pour les caustiques. Les
 * silures, eux, ne partent que si la lenteur continue sans une seule image à l'heure : un à-coup ne les retire jamais.
 */
internal class FrameWatch {
    private var lastFrameMillis: Long? = null
    private var firstFrameDrawn = false
    private var slowFrames = 0
    private var siluresLeaveAt: Long? = null

    /** L'image comptée juste avant était déjà trop lente. */
    private var previousSlow = false

    /** Les caustiques sont éteintes. */
    var causticsDropped: Boolean = false
        private set

    /** Compte l'image de l'instant [timeMillis] ; l'écart avec la précédente est le temps que celle-ci a pris. */
    fun watch(timeMillis: Long) {
        val last = lastFrameMillis
        lastFrameMillis = timeMillis
        when {
            last == null || siluresLeaveAt != null -> Unit
            !firstFrameDrawn -> firstFrameDrawn = true
            else -> count(timeMillis, gap = timeMillis - last)
        }
    }

    private fun count(
        timeMillis: Long,
        gap: Long,
    ) {
        val slow = gap > Goutte.CAUSTICS_FRAME_BUDGET_MS
        val frozen = gap >= Goutte.FROZEN_FRAME_MS
        if (slow) slowFrames++
        if (!causticsDropped) {
            if (frozen || slowFrames >= Goutte.CAUSTICS_DROPPED_FRAMES) {
                causticsDropped = true
                slowFrames = 0
                previousSlow = true
            }
            return
        }
        // Une image à l'heure : la lenteur ne continue pas, tout se recompte.
        if (!slow) {
            slowFrames = 0
        } else if ((frozen && previousSlow) || slowFrames >= Goutte.SILURES_DROPPED_FRAMES) {
            siluresLeaveAt = timeMillis
        }
        previousSlow = slow
    }

    /** La part de présence laissée aux silures à [timeMillis] : 1 tant que l'appareil suit, puis un fondu jusqu'à 0. */
    fun siluresPresence(timeMillis: Long): Float {
        val leaveAt = siluresLeaveAt ?: return 1f
        return (1f - (timeMillis - leaveAt).toFloat() / Goutte.SILURES_LEAVE_MS).coerceIn(0f, 1f)
    }
}
