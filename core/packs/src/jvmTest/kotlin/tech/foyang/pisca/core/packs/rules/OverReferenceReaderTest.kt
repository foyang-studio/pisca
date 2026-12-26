package tech.foyang.pisca.core.packs.rules

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.feed.OverReferenceParameters
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackFixtures
import tech.foyang.pisca.core.packs.PackFixtures.with
import tech.foyang.pisca.core.packs.PackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OverReferenceReaderTest {
    private val content = PackFixtures.json(EmbeddedPacks.RULES_ADVISOR)

    private fun pack(json: JsonObject) = Pack(PackType.Rule, "advisor-rules", "1.0.0", 2, json)

    private fun withA11(change: (JsonObject) -> JsonObject?): JsonObject =
        JsonObject(
            content +
                (
                    "rules" to
                        JsonArray(
                            content.getValue("rules").jsonArray.mapNotNull {
                                val rule = it.jsonObject
                                if (rule["id"] == JsonPrimitive("A11")) change(rule) else rule
                            },
                        )
                ),
        )

    private fun refusal(change: (JsonObject) -> JsonObject?) =
        assertFailsWith<InvalidPackException> { OverReferenceReader.read(pack(withA11(change))) }.errors

    @Test
    fun `les seuils d'A11 se lisent du pack de règles embarqué`() =
        runTest {
            assertEquals(
                OverReferenceParameters(ExactDecimal(25, 0), consecutiveDays = 3, windowDays = 7),
                OverReferenceReader.read(EmbeddedPacks.loader.load(EmbeddedPacks.RULES_ADVISOR)),
            )
        }

    @Test
    fun `une règle A11 absente ou des seuils incohérents sont refusés au chargement`() {
        assertEquals(listOf("rules : règle A11 absente"), refusal { null })
        assertEquals(listOf("rules[A11].params.windowDays.value : absent"), refusal { it.with("params.windowDays", null) })
        val incoherent = listOf("A11 : seuil positif ou nul, jours positifs et fenêtre au moins aussi longue attendus")
        assertEquals(incoherent, refusal { it.with("params.overReferencePct.value", JsonPrimitive(-1)) })
        assertEquals(incoherent, refusal { it.with("params.consecutiveDays.value", JsonPrimitive(0)) })
        assertEquals(incoherent, refusal { it.with("params.windowDays.value", JsonPrimitive(2)) })
    }

    @Test
    fun `un pack qui n'est pas un pack de règles est refusé`() {
        assertFailsWith<IllegalArgumentException> { OverReferenceReader.read(Pack(PackType.Species, "c", "1.0.0", 2, content)) }
    }
}
