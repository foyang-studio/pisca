package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.runtime.Immutable
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens

/** La version de l'écran d'ouverture que joue une situation (identite.md §5.2). */
public enum class OpeningVersion {
    /** Première ouverture, et la première après une mise à jour : 1 400 ms au plus, dévoilement compris. */
    Long,

    /** Ouverture courante : 700 ms au plus. */
    Short,

    /** Mouvement réduit : la composition finale d'un coup, fond uni, puis un fondu. */
    Static,

    /** Notification, raccourci, lien profond : pas d'écran d'ouverture, l'écran visé paraît dès ses données. */
    None,
}

/** Ce que l'écran d'ouverture montre à un instant. */
public enum class OpeningScene {
    /** La reprise exacte du splash système : fond uni, icône de 160 dp au centre, signature en bas. */
    System,

    /** Le concept A « Goutte », joué sur la part [OpeningFrame.progress] du temps qui reste. */
    Animated,

    /** La composition finale, d'un coup, sans mouvement. */
    Static,
}

/** Le dévoilement d'Aujourd'hui : un cercle qui part du point du i, ou un fondu. */
public enum class OpeningReveal { Circle, Fade }

/**
 * Une image de l'écran d'ouverture, calculée par [OpeningTimeline] à partir de l'horloge du processus.
 *
 * @property progress part du concept jouée, de 0 à 1 (scène animée).
 * @property holdMillis temps passé à attendre les données sur la composition finale ; le sonar en dépend.
 * @property revealProgress part du dévoilement, de 0 à 1 ; nulle avant le dévoilement.
 */
@Immutable
public data class OpeningFrame(
    val scene: OpeningScene,
    val progress: Float,
    val holdMillis: Long?,
    val revealProgress: Float?,
    val reveal: OpeningReveal,
) {
    /** Aujourd'hui est interactif dès le début du dévoilement : les 220 ms de découpe ne retardent aucun geste. */
    val isRevealing: Boolean get() = revealProgress != null

    /** Le dévoilement est fini : l'écran d'ouverture n'existe plus. */
    val isDone: Boolean get() = revealProgress != null && revealProgress >= 1f
}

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
     * L'instant du dévoilement : `max(plafond − dévoilement, données prêtes)`, ou dès un toucher si les
     * données sont prêtes. Nul tant que les données ne le sont pas.
     */
    public fun revealAt(
        dataReadyAt: Long?,
        tapAt: Long?,
    ): Long? {
        if (dataReadyAt == null) return null
        return when {
            version == OpeningVersion.None || version == OpeningVersion.Static -> maxOf(relayMillis, dataReadyAt)
            tapAt != null -> maxOf(tapAt, dataReadyAt, relayMillis)
            else -> maxOf(showEndMillis, dataReadyAt, relayMillis)
        }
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
        val holding = scene == OpeningScene.Animated && now >= showEndMillis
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
