package tech.foyang.pisca.core.model.species

/** Une marche de `meals.rule` : [meals] repas par jour sous [belowG] ; la dernière marche n'a pas de borne. */
public data class MealRule(
    val belowG: Double?,
    val meals: Int,
)
