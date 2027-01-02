package tech.foyang.pisca.core.model.species

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.pack.PackValue

/** Les horaires et le mode d'alimentation par défaut (`meals`), et la température supposée sans relevé (CA-20.4). */
public data class MealParameters(
    /** `meals.defaultTimes` : les heures par défaut, par nombre de repas (CA-20.5). */
    val defaultTimes: Map<Int, List<LocalTime>>,
    /** `meals.defaultMode` : le mode d'un bac qui n'a rien choisi. */
    val defaultMode: PackValue<FeedingMode>,
    val satietyPresets: List<SatietyPreset>,
    /** `meals.satietySchedulePresets.default`. */
    val defaultPresetId: String,
    /** `meals.habitLookbackDays` : jusqu'où remonter pour la quantité habituelle d'un repas (CA-20b.3). */
    val habitLookbackDays: PackValue<Int>,
    /** `meals.minIntervalMinutes` : le plus petit intervalle du remplissage automatique des heures (CA-29.2). */
    val minIntervalMinutes: PackValue<Int>,
    /** `meals.satietyAdjustStepBoxes` : le pas de correction, en boîtes (CA-20b.3). */
    val adjustStepBoxes: PackValue<ExactDecimal>,
    /** `water.defaultTempC`. */
    val defaultWaterTempC: PackValue<Double>,
) {
    init {
        require(defaultTimes.all { (meals, times) -> times.size == meals && times.zipWithNext().all { (a, b) -> a < b } }) {
            "meals.defaultTimes : autant d'heures croissantes que de repas attendues"
        }
        require(satietyPresets.any { it.id == defaultPresetId }) { "meals.satietySchedulePresets.default inconnu : $defaultPresetId" }
        require(habitLookbackDays.value > 0) { "meals.habitLookbackDays positif attendu" }
        require(minIntervalMinutes.value > 0) { "meals.minIntervalMinutes positif attendu" }
        require(adjustStepBoxes.value > ExactDecimal.ZERO) { "meals.satietyAdjustStepBoxes positif attendu" }
    }

    /** Le même pas en demi-unités, la plus petite mesure qui s'enregistre. */
    public val adjustStepHalves: Long get() = adjustStepBoxes.value.ceilTimes(HALVES_PER_BOX)

    public val defaultPreset: SatietyPreset get() = satietyPresets.first { it.id == defaultPresetId }

    private companion object {
        const val HALVES_PER_BOX = 2L
    }
}
