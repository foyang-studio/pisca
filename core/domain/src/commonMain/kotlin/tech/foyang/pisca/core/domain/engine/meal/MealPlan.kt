package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.ration.RationWarning

/**
 * Les repas d'un bac pour un jour (CA-20.1). [referenceG] est la ration calculée du jour, sans appétit, économie ni
 * jeûne : c'est à elle qu'on compare la quantité donnée (CA-20b.4, CA-29.6). Un bac vide n'a aucun repas.
 * Sans effectif ou sans poids moyen, la référence est inconnue ; le granulé ne demande que le poids.
 */
public data class MealPlan(
    val date: LocalDate,
    val meals: List<PlannedMeal>,
    val pelletMm: Reading<String>,
    val referenceG: Reading<Long>,
    val signals: Set<MealPlanSignal>,
    val warnings: Set<RationWarning>,
    val packVersion: String,
)
