package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.runtime.Immutable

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
