package tech.foyang.pisca.feature.stocking

import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingPreview
import tech.foyang.pisca.core.domain.stocking.StockingProblem

/**
 * @property desk le bac et le modèle de son espèce ; `null` tant qu'ils ne sont pas lus.
 * @property preview ce que l'app comprend de [entry], à chaque lettre tapée.
 * @property problems ce qu'il faut corriger ; vide avant la première tentative, puis tenu à jour.
 */
public data class StockingUiState(
    val phase: StockingPhase = StockingPhase.Loading,
    val desk: StockingDesk? = null,
    val entry: StockingEntry = StockingEntry(underWay = false),
    val preview: StockingPreview = StockingPreview(),
    val problems: List<StockingProblem> = emptyList(),
    val attempted: Boolean = false,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
) {
    /** Quitter maintenant perdrait une réponse. */
    val unsaved: Boolean get() = phase == StockingPhase.Form && desk != null && entry != desk.blank()

    /** Le bac dessiné a ses poissons : la réponse vient d'en mettre, même sans pouvoir dire combien. */
    val inhabited: Boolean get() = phase == StockingPhase.Saved || preview.stock != null
}
