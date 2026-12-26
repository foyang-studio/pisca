package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Le raccord de la ration entre la table FAO et la table de terrain (`ration.blend`, ADR-012). */
public data class RationBlend(
    val fromG: PackValue<Double>,
    val toG: PackValue<Double>,
    val fieldReferenceC: PackValue<Double>,
) {
    init {
        // α divise par toG − fromG.
        require(toG.value > fromG.value) { "ration.blend : toG (${toG.value}) doit dépasser fromG (${fromG.value})" }
    }
}
