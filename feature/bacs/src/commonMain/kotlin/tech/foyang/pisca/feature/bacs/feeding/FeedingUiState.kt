package tech.foyang.pisca.feature.bacs.feeding

import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * @property desk le bac et ce que son espèce propose ; `null` tant qu'ils ne sont pas lus.
 * @property answers les réponses à « Je ne sais pas », dans l'ordre ; `null` quand l'éleveur connaît sa méthode.
 * @property problems ce qu'il faut corriger ; vide avant la première tentative, puis tenu à jour.
 */
public data class FeedingUiState(
    val phase: FeedingPhase = FeedingPhase.Loading,
    val desk: FeedingDesk? = null,
    val entry: FeedingEntry = FeedingEntry(FeedingMode.Satiety),
    val answers: List<Boolean>? = null,
    val problems: Set<FeedingProblem> = emptySet(),
    val attempted: Boolean = false,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
) {
    /** Quitter maintenant perdrait une réponse. */
    val unsaved: Boolean get() = phase == FeedingPhase.Form && desk != null && entry != desk.start
}
