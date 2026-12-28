package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.runtime.Immutable
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens

/**
 * Le déroulé de l'écran d'ouverture (ADR-004, identite.md §5.2). Il dure le même temps sur tous les appareils, compté
 * depuis le relais du splash système : le démarrage, rapide ou lent, ne lui prend rien (décision du fondateur du
 * 2026-12-26). Un toucher l'abrège. Les instants se lisent sur l'horloge du processus.
 *
 * @param version la version jouée.
 * @param relayMillis l'instant où l'écran Compose prend le relais du splash système.
 */
@Immutable
public class OpeningTimeline(
    public val version: OpeningVersion,
    public val relayMillis: Long,
) {
    private val duration: Long =
        when (version) {
            OpeningVersion.Long -> MotionTokens.Splash.LONG_MAX_MS.toLong()
            else -> MotionTokens.Splash.SHORT_MAX_MS.toLong()
        }

    /** L'animation, sans le dévoilement qui la suit. */
    internal val span: Long = duration - HANDOFF

    /** Fin de l'animation. */
    public val showEndMillis: Long = relayMillis + span

    /**
     * L'instant du dévoilement : `max(fin de l'animation, données prêtes)`. Un toucher ne peut que
     * l'avancer, jamais avant les données ni le relais. Nul tant que les données ne sont pas prêtes.
     */
    public fun revealAt(
        dataReadyAt: Long?,
        tapAt: Long?,
    ): Long? {
        if (dataReadyAt == null) return null
        val played = version == OpeningVersion.Long || version == OpeningVersion.Short
        val natural = if (played) maxOf(showEndMillis, dataReadyAt) else maxOf(relayMillis, dataReadyAt)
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
        val progress = ((now - relayMillis).toFloat() / span).coerceIn(0f, 1f)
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

        /** Le plus long temps laissé au premier écran pour se lire, compté depuis son arrivée sous l'ouverture. */
        public val FIRST_SCREEN_MAX: Long = MotionTokens.Splash.FIRST_SCREEN_MAX_MS.toLong()
    }
}
