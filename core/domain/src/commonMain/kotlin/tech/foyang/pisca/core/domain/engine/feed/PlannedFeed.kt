package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.LocalDate

/** L'aliment prévu pour un jour : le granulé et sa quantité en grammes entiers (ADR-006 §4). */
public data class PlannedFeed(
    val date: LocalDate,
    val pelletMm: String,
    val grams: Long,
) {
    init {
        require(grams >= 0) { "quantité négative : $grams" }
    }
}
