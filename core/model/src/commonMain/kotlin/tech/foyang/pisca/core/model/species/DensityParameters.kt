package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Densité maximale conseillée (`density`) et survie attendue sur le cycle (`stocking.expectedSurvival`). */
public data class DensityParameters(
    val maxKgPerM3Static: PackValue<Double>,
    val maxKgPerM3DailyRenewal: PackValue<Double>,
    val expectedSurvival: PackValue<Double>,
) {
    init {
        require(maxKgPerM3Static.value > 0 && maxKgPerM3DailyRenewal.value > 0) { "density : maxima positifs attendus" }
        require(expectedSurvival.value > 0 && expectedSurvival.value <= 1) {
            "stocking.expectedSurvival hors de ]0, 1] : ${expectedSurvival.value}"
        }
    }
}
