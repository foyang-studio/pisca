package tech.foyang.pisca.core.charts.growth

import tech.foyang.pisca.core.model.Estimate

/** Le poids moyen prévu d'un poisson au jour [day] du cycle, en grammes, avec sa fourchette (CA-12.2). */
public data class ForecastPoint(
    val day: Int,
    val grams: Estimate,
)
