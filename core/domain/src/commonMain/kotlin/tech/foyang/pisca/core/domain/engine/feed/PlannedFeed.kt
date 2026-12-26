package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.twin.WeightSignal

/**
 * L'aliment prévu pour un jour : le granulé et sa quantité en grammes entiers (ADR-006 §4), avec les signaux du
 * poids de ce jour (hors de la courbe), les mêmes que ceux du jumeau.
 */
public data class PlannedFeed(
    val date: LocalDate,
    val pelletMm: String,
    val grams: Long,
    val signals: Set<WeightSignal> = emptySet(),
) {
    init {
        require(grams >= 0) { "quantité négative : $grams" }
    }
}
