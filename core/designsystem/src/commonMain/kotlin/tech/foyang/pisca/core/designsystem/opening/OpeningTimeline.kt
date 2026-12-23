package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.runtime.Immutable
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens

/**
 * Le déroulé de l'écran d'ouverture (ADR-004, identite.md §5.2), sur une seule horloge : celle du processus,
 * `t = 0` au lancement. Un appareil lent, qui rend la main tard, voit une animation comprimée, jamais décalée.
 *
 * @param version la version jouée.
 * @param relayMillis l'instant où l'écran Compose prend le relais du splash système.
 */
@Immutable
public class OpeningTimeline(
    public val version: OpeningVersion,
    public val relayMillis: Long,
) {
    private val ceiling: Long =
        when (version) {
            OpeningVersion.Long -> MotionTokens.Splash.LONG_MAX_MS.toLong()
            else -> MotionTokens.Splash.SHORT_MAX_MS.toLong()
        }

    /** Fin de l'animation : le plafond de la version moins la durée du dévoilement. */
    public val showEndMillis: Long = ceiling - HANDOFF

    internal val span: Long = (showEndMillis - relayMillis).coerceAtLeast(0)

    /**
     * L'instant du dévoilement : `max(plafond − dévoilement, données prêtes)`. Un toucher ne peut que
     * l'avancer, jamais avant les données ni le relais. Nul tant que les données ne sont pas prêtes.
     */
    public fun revealAt(
        dataReadyAt: Long?,
        tapAt: Long?,
    ): Long? {
        if (dataReadyAt == null) return null
        val played = version == OpeningVersion.Long || version == OpeningVersion.Short
        val natural = if (played) maxOf(showEndMillis, dataReadyAt, relayMillis) else maxOf(relayMillis, dataReadyAt)
        return if (tapAt == null || !played) natural else minOf(natural, maxOf(tapAt, dataReadyAt, relayMillis))
    }

    /** L'image à l'instant [now] de l'horloge du processus. */
    public fun frameAt(
        now: Long,
        dataReadyAt: Long?,
        tapAt: Long? = null,
    ): OpeningFrame {
        val reveal = revealAt(dataReadyAt, tapAt)
        val kind = if (version == OpeningVersion.Long || version == OpeningVersion.Short) OpeningReveal.Circle else OpeningReveal.Fade
        val scene =
            when {
                now < relayMillis || version == OpeningVersion.None -> OpeningScene.System
                version == OpeningVersion.Static -> OpeningScene.Static
                else -> OpeningScene.Animated
            }
        // S'il reste moins que la durée du dévoilement, on passe à la composition finale sans animer.
        val progress = if (span == 0L) 1f else ((now - relayMillis).toFloat() / span).coerceIn(0f, 1f)
        // Le sonar dit « j'attends les données » : il se tait dès que le dévoilement commence.
        val holding = scene == OpeningScene.Animated && now >= showEndMillis && (reveal == null || now < reveal)
        return OpeningFrame(
            scene = scene,
            progress = if (scene == OpeningScene.Animated) progress else 1f,
            holdMillis = if (holding) now - showEndMillis else null,
            revealProgress = reveal?.takeIf { now >= it }?.let { ((now - it).toFloat() / HANDOFF).coerceIn(0f, 1f) },
            reveal = kind,
        )
    }

    public companion object {
        /** Durée du dévoilement d'Aujourd'hui. */
        public val HANDOFF: Long = MotionTokens.Splash.HANDOFF_MS.toLong()
    }
}
