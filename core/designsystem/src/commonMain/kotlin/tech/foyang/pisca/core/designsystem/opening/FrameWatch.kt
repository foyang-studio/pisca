package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte

/**
 * Ce que l'ouverture abandonne sur un appareil trop lent (identite.md §5.5, ADR-016) : les caustiques d'abord, qui
 * coûtent le plus, puis les silures. Rien ne revient ensuite.
 *
 * Une image est perdue quand elle arrive au-delà du budget. La première ne compte pas : au démarrage à froid, un bon
 * téléphone y passe près d'une demi-seconde. Une image figée ([Goutte.FROZEN_FRAME_MS]) suffit pour les caustiques.
 *
 * Les silures ne partent que si la lenteur continue après elles : [Goutte.SILURES_FROZEN_FRAMES] images figées de suite, ou
 * [Goutte.SILURES_DROPPED_FRAMES] images lentes de suite, une image figée ne comptant là que pour une. Une image à l'heure
 * remet les deux comptes à zéro, et celle qui éteint les caustiques ne compte pas : un à-coup ne les retire jamais.
 */
internal class FrameWatch {
    private var lastFrameMillis: Long? = null
    private var firstFrameDrawn = false
    private var slowFrames = 0
    private var frozenFrames = 0
    private var siluresLeaveAt: Long? = null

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
        if (!causticsDropped) {
            if (slow) slowFrames++
            causticsDropped = frozen || slowFrames >= Goutte.CAUSTICS_DROPPED_FRAMES
            if (causticsDropped) slowFrames = 0
            return
        }
        slowFrames = if (slow) slowFrames + 1 else 0
        frozenFrames = if (frozen) frozenFrames + 1 else 0
        if (frozenFrames >= Goutte.SILURES_FROZEN_FRAMES || slowFrames >= Goutte.SILURES_DROPPED_FRAMES) siluresLeaveAt = timeMillis
    }

    /** La part de présence laissée aux silures à [timeMillis] : 1 tant que l'appareil suit, puis un fondu jusqu'à 0. */
    fun siluresPresence(timeMillis: Long): Float {
        val leaveAt = siluresLeaveAt ?: return 1f
        return (1f - (timeMillis - leaveAt).toFloat() / Goutte.SILURES_LEAVE_MS).coerceIn(0f, 1f)
    }
}
