package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * L'aliment donné à un bac un jour, et la référence de ce jour ([MealPlan.referenceG]), figée ce jour-là : un poids
 * ou un pack corrigé depuis ne réécrit pas le passé. Un jour sans saisie n'a pas de ligne.
 */
public data class DailyFeed(
    val date: LocalDate,
    val mode: FeedingMode,
    val givenG: Long,
    val referenceG: Long,
) {
    init {
        require(givenG >= 0 && referenceG >= 0) { "quantités positives ou nulles attendues" }
    }
}
