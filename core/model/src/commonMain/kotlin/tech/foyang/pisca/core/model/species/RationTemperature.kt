package tech.foyang.pisca.core.model.species

/**
 * Les bornes de température de la ration (`ration.temperature`) : au-dessus de [alertAboveC], la ligne de
 * [maxTableC] et une alerte ; à [veryReducedAtOrBelowC] ou moins, « alimentation très réduite ».
 */
public data class RationTemperature(
    val maxTableC: Double,
    val alertAboveC: Double,
    val veryReducedAtOrBelowC: Double,
)
