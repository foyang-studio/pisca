package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Les seuils de l'indice de consommation (`fcr`) : « bon » jusqu'à [good] compris, « mauvais » au-delà de [bad]. */
public data class FcrThresholds(
    val good: PackValue<Double>,
    val bad: PackValue<Double>,
    val target: PackValue<Double>,
)
