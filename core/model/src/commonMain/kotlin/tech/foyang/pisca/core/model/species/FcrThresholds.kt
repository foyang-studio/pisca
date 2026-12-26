package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.pack.PackValue

/** Les seuils de l'indice de consommation (`fcr`) : « bon » jusqu'à [good] compris, « mauvais » au-delà de [bad]. */
public data class FcrThresholds(
    val good: PackValue<ExactDecimal>,
    val bad: PackValue<ExactDecimal>,
    val target: PackValue<ExactDecimal>,
) {
    init {
        require(!good.value.isNegative && good.value <= bad.value) { "fcr : seuils 0 ≤ good ≤ bad attendus : ${good.value}, ${bad.value}" }
    }
}
