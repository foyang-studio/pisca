package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Le jeûne avant une pêche (`harvest.fastHoursMin`, `harvest.fastHoursMax`, CA-24.1), en heures. */
public data class HarvestFastParameters(
    val minHours: PackValue<Double>,
    val maxHours: PackValue<Double>,
) {
    init {
        require(minHours.value > 0 && minHours.value <= maxHours.value) { "harvest : 0 < fastHoursMin ≤ fastHoursMax attendu" }
    }
}
