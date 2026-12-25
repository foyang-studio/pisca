package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Densité maximale conseillée (`density`) et survie attendue sur le cycle (`stocking.expectedSurvival`). */
public data class DensityParameters(
    val maxKgPerM3Static: PackValue<Double>,
    val maxKgPerM3DailyRenewal: PackValue<Double>,
    val expectedSurvival: PackValue<Double>,
)
