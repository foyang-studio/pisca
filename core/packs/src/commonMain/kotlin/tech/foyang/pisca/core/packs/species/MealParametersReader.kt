package tech.foyang.pisca.core.packs.species

import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import tech.foyang.pisca.core.model.species.AppetiteParameters
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.HarvestFastParameters
import tech.foyang.pisca.core.model.species.MealParameters
import tech.foyang.pisca.core.model.species.SatietyPreset

/** Les parties du SpeciesPack que lit le plan de repas : horaires, mode, appétit, jeûne avant une pêche. */
internal object MealParametersReader {
    /** La seule règle de préremplissage que le moteur sait appliquer (CA-20b.3). */
    private const val PREFILL = "same_meal_last_given_day"

    fun meals(fields: PackFields): MealParameters {
        val prefill = fields.string("meals.satietyPrefill.value")
        require(prefill == PREFILL) { "meals.satietyPrefill inconnu : $prefill" }
        return MealParameters(
            // À côté des nombres de repas, l'objet porte sa source et son statut.
            defaultTimes =
                fields
                    .obj("meals.defaultTimes")
                    .orEmpty()
                    .mapNotNull { (key, times) ->
                        key.toIntOrNull()?.let { it to times(fields, times, "meals.defaultTimes.$key") }
                    }.toMap(),
            defaultMode = fields.packValue("meals.defaultMode", FeedingMode.Calculated) { mode(fields) },
            satietyPresets =
                fields.objects("meals.satietySchedulePresets.presets").mapIndexed { index, preset ->
                    SatietyPreset(preset.string("id"), times(preset, preset.array("times"), "times"))
                        .also { fields.adopt("meals.satietySchedulePresets.presets[$index]", preset) }
                },
            defaultPresetId = fields.string("meals.satietySchedulePresets.default"),
            habitLookbackDays = fields.packValue("meals.habitLookbackDays", 1) { fields.int("meals.habitLookbackDays.value") },
            minIntervalMinutes = fields.packValue("meals.minIntervalMinutes", 1) { fields.int("meals.minIntervalMinutes.value") },
            adjustStepBoxes = fields.decimalValue("meals.satietyAdjustStepBoxes"),
            defaultWaterTempC = fields.doubleValue("water.defaultTempC"),
        )
    }

    fun appetite(fields: PackFields): AppetiteParameters =
        AppetiteParameters(
            stepUp = fields.doubleValue("ration.appetite.stepUpAfterTwoEmptyMeals"),
            stepDown = fields.doubleValue("ration.appetite.stepDownOnLeftover"),
            refusalNextDay = fields.doubleValue("ration.appetite.refusalNextDayFactor"),
            kMin = fields.doubleValue("ration.appetite.kMin"),
            kMax = fields.doubleValue("ration.appetite.kMax"),
        )

    fun harvestFast(fields: PackFields): HarvestFastParameters =
        HarvestFastParameters(fields.doubleValue("harvest.fastHoursMin"), fields.doubleValue("harvest.fastHoursMax"))

    private fun mode(fields: PackFields): FeedingMode {
        val id = fields.string("meals.defaultMode.value")
        return FeedingMode.of(id) ?: FeedingMode.Calculated.also { fields.errors += "meals.defaultMode.value : mode inconnu « $id »" }
    }

    private fun times(
        fields: PackFields,
        element: JsonElement?,
        path: String,
    ): List<LocalTime> =
        (element as? JsonArray).orEmpty().mapIndexedNotNull { index, item ->
            (item as? JsonPrimitive)?.let { runCatching { LocalTime.parse(it.content) }.getOrNull() }
                ?: null.also { fields.errors += "$path[$index] : heure attendue" }
        }
}
