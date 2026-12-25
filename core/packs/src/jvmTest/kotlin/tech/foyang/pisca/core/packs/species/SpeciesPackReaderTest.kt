package tech.foyang.pisca.core.packs.species

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import tech.foyang.pisca.core.model.pack.PackConfidence
import tech.foyang.pisca.core.model.pack.PackStatus
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackFixtures
import tech.foyang.pisca.core.packs.PackFixtures.with
import tech.foyang.pisca.core.packs.PackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpeciesPackReaderTest {
    private val content = PackFixtures.json(EmbeddedPacks.SPECIES_CLARIAS)

    private fun read(json: JsonObject) = SpeciesPackReader.read(Pack(PackType.Species, "clarias-gariepinus", "2.2.0", 2, json))

    private fun errorsOf(json: JsonObject) = assertFailsWith<InvalidPackException> { read(json) }.errors

    private fun array(vararg items: kotlinx.serialization.json.JsonElement) = JsonArray(items.toList())

    @Test
    fun `le SpeciesPack embarqué se lit en entier dans les classes typées`() =
        runTest {
            val species = SpeciesPackReader.read(EmbeddedPacks.loader.load(EmbeddedPacks.SPECIES_CLARIAS))
            assertEquals("clarias-gariepinus", species.packId)
            assertEquals("2.2.0", species.packVersion)
            with(species.ration) {
                assertEquals(listOf(5.5, 17.5, 37.5, 75.0, 200.0, 550.0), faoTable.weightAnchorsG)
                assertEquals(9, faoTable.pct.size)
                assertEquals(3.1, faoTable.pct[6][5])
                assertEquals(1.0, faoTable.lowestWeightG)
                assertEquals(550.0, blend.fromG.value)
                assertEquals(900.0, blend.toG.value)
                assertEquals(28.0, blend.fieldReferenceC.value)
                assertEquals(PackStatus.Hypothesis, blend.fromG.status)
                assertTrue(blend.fromG.editable)
                assertEquals(15, fieldTable.size)
                assertEquals("0.9-1.3", fieldTable.first().pelletMm)
                assertEquals(32.0, temperature.alertAboveC)
                assertEquals(16.0, temperature.veryReducedAtOrBelowC)
                assertEquals(2_000.0, weightCeilingG.value)
                assertEquals(0.75, appetiteEconomy.value)
                assertEquals(listOf(10.0, 100.0, 800.0, null), meals.map { it.belowG })
            }
            assertEquals(
                setOf("field", "optimal"),
                species.growth.curves
                    .map { it.id }
                    .toSet(),
            )
            assertEquals(13, species.growth.defaultCurve.points.size)
            assertEquals(1.2, species.fcr.good.value)
            assertEquals(1.6, species.fcr.bad.value)
            assertEquals(40.0, species.density.maxKgPerM3Static.value)
            assertEquals(0.9, species.density.expectedSurvival.value)
            with(species.mortality.undeclaredDailyRate) {
                assertEquals(0.0005, value)
                assertEquals(PackStatus.Hypothesis, status)
                assertEquals(PackConfidence.Low, confidence)
                assertEquals("fraction/jour", unit)
                assertEquals("researchA", source)
                assertTrue(editable)
                assertTrue(note!!.startsWith("ADR-006 §5"))
            }
            assertEquals(PackStatus.Calculated, species.mortality.defaultDailyRate.status)
            assertNull(species.mortality.defaultDailyRate.confidence)
        }

    @Test
    fun `un champ absent est refusé au chargement, avec son chemin`() {
        assertEquals(listOf("fcr.good : absent"), errorsOf(content.with("fcr.good", null)))
        assertEquals(listOf("mortality.undeclaredDailyRate : absent"), errorsOf(content.with("mortality.undeclaredDailyRate", null)))
    }

    @Test
    fun `un champ d'un autre type est refusé, avec son chemin`() {
        assertEquals(listOf("fcr.good.value : type inattendu"), errorsOf(content.with("fcr.good.value", JsonPrimitive("1.2"))))
        assertEquals(listOf("growth.defaultCurve : type inattendu"), errorsOf(content.with("growth.defaultCurve", JsonPrimitive(1))))
        assertEquals(listOf("growth.curves : type inattendu"), errorsOf(content.with("growth.curves", JsonArray(emptyList()))))
        val unknownStatus = content.with("density.maxKgPerM3Static.status", JsonPrimitive("GUESS"))
        assertEquals(listOf("density.maxKgPerM3Static.status : statut inconnu"), errorsOf(unknownStatus))
    }

    @Test
    fun `les erreurs des tables portent l'indice de l'élément fautif`() {
        val badRow = content.with("feedingTable.rows", JsonArray(listOf(JsonPrimitive(1))))
        assertTrue("feedingTable.rows[0] : objet attendu" in errorsOf(badRow))
        val rowWithoutPellet = JsonObject(listOf("fromG", "toG", "pctMin", "pctMax").associateWith { JsonPrimitive(1) })
        val noPellet = content.with("feedingTable.rows", JsonArray(listOf(rowWithoutPellet)))
        assertEquals(listOf("feedingTable.rows[0].pelletMm : absent"), errorsOf(noPellet))
        val badAnchor = content.with("ration.faoTable.weightAnchorsG", JsonArray(listOf(JsonPrimitive("x")) + (1..5).map(::JsonPrimitive)))
        assertEquals(listOf("ration.faoTable.weightAnchorsG[0] : nombre attendu"), errorsOf(badAnchor))
        val badCell = content.with("ration.faoTable.pct", JsonArray(List(9) { JsonArray(List(6) { JsonNull }) }))
        assertEquals(54, errorsOf(badCell).size)
        val badPoint = content.with("growth.curves.field.points", array(array(JsonPrimitive(0)), array(JsonPrimitive(1), JsonPrimitive(2))))
        assertEquals(listOf("growth.curves.field.points[0][1] : nombre attendu"), errorsOf(badPoint))
        val badRule = JsonObject(mapOf("belowG" to JsonNull, "meals" to JsonPrimitive("un")))
        val badMeal = content.with("meals.rule", array(badRule))
        assertEquals(listOf("meals.rule[0].meals : type inattendu"), errorsOf(badMeal))
        val noClasses = content.with("ration.faoTable.weightClassesG", JsonArray(emptyList()))
        assertEquals(listOf("ration.faoTable.weightClassesG[0][0] : nombre attendu"), errorsOf(noClasses))
    }

    @Test
    fun `une table incohérente est refusée avec la règle qu'elle viole`() {
        val fallingPoints = array(array(JsonPrimitive(0), JsonPrimitive(10)), array(JsonPrimitive(14), JsonPrimitive(5)))
        val falling = content.with("growth.curves.field.points", fallingPoints)
        assertEquals(listOf("courbe field : jours et poids croissants"), errorsOf(falling))
        assertEquals(listOf("courbe par défaut absente : nulle"), errorsOf(content.with("growth.defaultCurve", JsonPrimitive("nulle"))))
    }

    @Test
    fun `un pack qui n'est pas un SpeciesPack est refusé`() {
        assertFailsWith<IllegalArgumentException> { SpeciesPackReader.read(Pack(PackType.Country, "CM", "2.0.0", 2, content)) }
    }
}
