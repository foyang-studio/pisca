package tech.foyang.pisca.feature.bacs.feeding

import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.model.species.FeedingMode

/** Ce que l'éleveur peut faire sur l'écran de la méthode. */
public interface FeedingActions {
    /** [change] part toujours de la saisie la plus récente. */
    public fun edit(change: (FeedingEntry) -> FeedingEntry)

    public fun choose(mode: FeedingMode)

    /** « Je ne sais pas » : les réponses données jusqu'ici, aucune pour commencer. */
    public fun ask(answers: List<Boolean>)

    /** Enregistre, ou montre ce qu'il faut corriger. Après une panne, un nouvel appel réessaie. */
    public fun submit()

    /** Relit le bac, après une lecture ratée. */
    public fun retry()
}
