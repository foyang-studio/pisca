package tech.foyang.pisca.core.packs.species

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
import kotlin.test.assertTrue

/** Les clés du jumeau (SpeciesPack 2.3.0) et les bornes ajoutées après la revue de la #27. */
class TwinParametersReaderTest {
    private val content = PackFixtures.json(EmbeddedPacks.SPECIES_CLARIAS)

    private fun refusal(json: JsonObject) =
        assertFailsWith<InvalidPackException> { SpeciesPackReader.read(Pack(PackType.Species, "clarias-gariepinus", "2.3.0", 2, json)) }
            .errors
            .single()

    @Test
    fun `les clés du jumeau se lisent du pack embarqué`() =
        runTest {
            val twin = SpeciesPackReader.read(EmbeddedPacks.loader.load(EmbeddedPacks.SPECIES_CLARIAS)).twin
            assertEquals(10.0, twin.defaultSpreadPct.value)
            assertEquals(1.96, twin.sampleConfidenceZ.value)
            assertEquals(PackStatus.Calculated, twin.sampleConfidenceZ.status)
            assertEquals(1.0, twin.driftPctPerDay.value)
            assertEquals(25.0, twin.curveOnlySpreadPct.value)
            assertEquals(3.0, twin.implausibleGrowthFactor.value)
            assertEquals(7.0, twin.implausibleWithinDays.value)
            assertEquals(800.0, twin.targetWeightG.value)
            assertEquals(10.0, twin.weighingReminderDays.value)
            assertTrue(twin.driftPctPerDay.editable)
        }

    @Test
    fun `une clé du jumeau absente est refusée avec son chemin`() {
        assertEquals("growth.driftPctPerDay : absent", refusal(content.with("growth.driftPctPerDay", null)))
    }

    @Test
    fun `des fourchettes ou des seuils hors de leur domaine sont refusés au chargement`() {
        assertTrue(refusal(content.with("weighing.defaultSpreadPct.value", JsonPrimitive(-1))).startsWith("weighing, growth"))
        assertTrue(refusal(content.with("growth.driftPctPerDay.value", JsonPrimitive(-1))).startsWith("weighing, growth"))
        assertTrue(refusal(content.with("growth.curveOnlySpreadPct.value", JsonPrimitive(-1))).startsWith("weighing, growth"))
        assertTrue(refusal(content.with("weighing.sampleConfidenceZ.value", JsonPrimitive(0))).startsWith("weighing.sampleConfidenceZ"))
        assertTrue(refusal(content.with("weighing.implausibleGrowthFactor.value", JsonPrimitive(1))).startsWith("weighing : facteur"))
        assertTrue(refusal(content.with("weighing.implausibleWithinDays.value", JsonPrimitive(0))).startsWith("weighing : facteur"))
        assertTrue(refusal(content.with("harvest.defaultTargetWeightG.value", JsonPrimitive(0))).startsWith("harvest.defaultTargetWeightG"))
        assertTrue(refusal(content.with("sampling.reminderDays.value", JsonPrimitive(0))).startsWith("sampling.reminderDays"))
    }

    @Test
    fun `la survie au-dessus de 1 est refusée, 1 est acceptée (revue de la #27)`() {
        assertTrue(
            refusal(content.with("stocking.expectedSurvival.value", JsonPrimitive(1.5))).startsWith("stocking.expectedSurvival hors"),
        )
        val whole = content.with("stocking.expectedSurvival.value", JsonPrimitive(1))
        assertEquals(
            1.0,
            SpeciesPackReader
                .read(Pack(PackType.Species, "c", "2.3.0", 2, whole))
                .density.expectedSurvival.value,
        )
    }

    @Test
    fun `un taux de mortalité trop fin pour un calcul sans débordement est refusé au chargement (revue de la #27)`() {
        // Neuf décimales passent : ⌈N × u × j⌉ ne peut alors déborder pour aucun N × j. Dix sont refusées.
        val nine = content.with("mortality.undeclaredDailyRate.value", JsonPrimitive("0.000500001".toBigDecimal()))
        assertEquals(
            9,
            SpeciesPackReader
                .read(Pack(PackType.Species, "c", "2.3.0", 2, nine))
                .mortality.undeclaredDailyRate.value.scale,
        )
        val ten = content.with("mortality.undeclaredDailyRate.value", JsonPrimitive("0.0005000001".toBigDecimal()))
        assertEquals("mortality.undeclaredDailyRate : plus de 9 décimales", refusal(ten))
    }
}
