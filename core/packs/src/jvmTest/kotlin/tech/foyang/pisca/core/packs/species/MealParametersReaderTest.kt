package tech.foyang.pisca.core.packs.species

import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.pack.PackStatus
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackFixtures
import tech.foyang.pisca.core.packs.PackFixtures.with
import tech.foyang.pisca.core.packs.PackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Les clés du plan de repas (US-20 à US-24). */
class MealParametersReaderTest {
    private val content = PackFixtures.json(EmbeddedPacks.SPECIES_CLARIAS)

    private fun read(json: JsonObject) = SpeciesPackReader.read(Pack(PackType.Species, "clarias-gariepinus", "2.3.0", 2, json))

    private fun refusal(
        path: String,
        value: JsonElement?,
    ) = assertFailsWith<InvalidPackException> { read(content.with(path, value)) }.errors.first()

    @Test
    fun `les clés du plan de repas se lisent du pack embarqué`() {
        val species = read(content)
        assertEquals((1..6).toSet(), species.meals.defaultTimes.keys)
        assertEquals(listOf(LocalTime(8, 0), LocalTime(17, 30)), species.meals.defaultTimes[2])
        assertEquals(FeedingMode.Satiety, species.meals.defaultMode.value)
        assertEquals(PackStatus.Hypothesis, species.meals.defaultMode.status)
        assertEquals(listOf(7, 11, 15, 19).map { LocalTime(it, 0) }, species.meals.defaultPreset.times)
        assertEquals(3, species.meals.satietyPresets.size)
        assertEquals(ExactDecimal.parse("0.5"), species.meals.adjustStepBoxes.value)
        assertEquals(7, species.meals.habitLookbackDays.value)
        assertEquals(PackStatus.Hypothesis, species.meals.habitLookbackDays.status)
        assertEquals(60, species.meals.minIntervalMinutes.value)
        assertEquals(PackStatus.Hypothesis, species.meals.minIntervalMinutes.status)
        assertEquals(26.0, species.meals.defaultWaterTempC.value)
        with(species.appetite) {
            assertEquals(listOf(1.1, 0.9, 0.5, 0.5, 1.2), listOf(stepUp, stepDown, refusalNextDay, kMin, kMax).map { it.value })
        }
        assertEquals(24.0 to 48.0, species.harvestFast.minHours.value to species.harvestFast.maxHours.value)
    }

    @Test
    fun `une heure, un mode ou une règle inconnus sont refusés avec leur chemin`() {
        val badTimes = JsonArray(listOf(JsonPrimitive("8 h"), JsonNull))
        assertEquals("meals.defaultTimes.2[0] : heure attendue", refusal("meals.defaultTimes.2", badTimes))
        assertEquals("meals.defaultTimes.2[0] : heure attendue", refusal("meals.defaultTimes.2", JsonArray(listOf(JsonObject(emptyMap())))))
        assertEquals("meals.defaultMode.value : mode inconnu « x »", refusal("meals.defaultMode.value", JsonPrimitive("x")))
        assertEquals("meals.defaultMode : absent", refusal("meals.defaultMode", null))
        assertEquals("meals.satietyPrefill inconnu : x", refusal("meals.satietyPrefill.value", JsonPrimitive("x")))
        assertEquals("harvest.fastHoursMin : absent", refusal("harvest.fastHoursMin", null))
    }

    @Test
    fun `des horaires, des bornes ou un jeûne incohérents sont refusés au chargement`() {
        val times = { hours: List<String> -> JsonArray(hours.map(::JsonPrimitive)) }
        assertTrue(refusal("meals.defaultTimes.2", times(listOf("08:00"))).startsWith("meals.defaultTimes"))
        assertTrue(refusal("meals.defaultTimes.2", times(listOf("17:30", "08:00"))).startsWith("meals.defaultTimes"))
        assertEquals("meals.defaultTimes : aucune heure pour 2 repas", refusal("meals.defaultTimes.2", null))
        assertTrue(refusal("meals.satietySchedulePresets.default", JsonPrimitive("x")).startsWith("meals.satietySchedulePresets.default"))
        assertEquals("meals.habitLookbackDays positif attendu", refusal("meals.habitLookbackDays.value", JsonPrimitive(0)))
        assertEquals("meals.minIntervalMinutes positif attendu", refusal("meals.minIntervalMinutes.value", JsonPrimitive(0)))
        assertEquals("meals.habitLookbackDays : absent", refusal("meals.habitLookbackDays", null))
        assertTrue(refusal("meals.satietyAdjustStepBoxes.value", JsonPrimitive(0)).startsWith("meals.satietyAdjustStepBoxes"))

        fun preset(vararg hours: String) =
            JsonArray(listOf(JsonObject(mapOf("id" to JsonPrimitive("every4h_7_19"), "times" to times(hours.toList())))))
        assertEquals("every4h_7_19 : heures croissantes attendues", refusal("meals.satietySchedulePresets.presets", preset()))
        assertEquals(
            "every4h_7_19 : heures croissantes attendues",
            refusal("meals.satietySchedulePresets.presets", preset("11:00", "07:00")),
        )

        val appetite = { key: String, value: Double -> refusal("ration.appetite.$key.value", JsonPrimitive(value)) }
        assertTrue(appetite("stepUpAfterTwoEmptyMeals", 0.9).startsWith("ration.appetite : hausse"))
        assertTrue(appetite("stepDownOnLeftover", 1.1).startsWith("ration.appetite : hausse"))
        assertTrue(appetite("refusalNextDayFactor", -0.1).startsWith("ration.appetite : hausse"))
        assertTrue(appetite("kMin", 0.0).startsWith("ration.appetite : 0 < kMin"))
        assertTrue(appetite("kMin", 1.1).startsWith("ration.appetite : 0 < kMin"))
        assertTrue(appetite("kMax", 0.9).startsWith("ration.appetite : 0 < kMin"))
        assertTrue(refusal("harvest.fastHoursMin.value", JsonPrimitive(0)).startsWith("harvest : 0 <"))
        assertTrue(refusal("harvest.fastHoursMin.value", JsonPrimitive(72)).startsWith("harvest : 0 <"))
    }
}
