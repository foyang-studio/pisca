package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * L'aliment donné à un bac un jour, et la référence de ce jour ([MealPlan.referenceG]), figée ce jour-là : un poids
 * ou un pack corrigé depuis ne réécrit pas le passé. Un jour sans saisie n'a pas de ligne. Un repas en unités sans poids
 * rend [givenG] inconnu ; sans effectif ou sans poids moyen, c'est [referenceG] qui l'est.
 */
public data class DailyFeed(
    val date: LocalDate,
    val mode: FeedingMode,
    val givenG: Reading<Long>,
    val referenceG: Reading<Long>,
) {
    init {
        require(listOf(givenG, referenceG).all { (it.valueOrNull ?: 0) >= 0 }) { "quantités positives ou nulles attendues" }
    }
}
