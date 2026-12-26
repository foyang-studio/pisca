package tech.foyang.pisca.core.packs.rules

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.model.feed.OrderTiming
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackFixtures
import tech.foyang.pisca.core.packs.PackFixtures.with
import tech.foyang.pisca.core.packs.PackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OrderTimingReaderTest {
    private val content = PackFixtures.json(EmbeddedPacks.RULES_ADVISOR)

    private fun pack(json: JsonObject) = Pack(PackType.Rule, "advisor-rules", "1.0.0", 2, json)

    private fun withR2(change: (JsonObject) -> JsonObject): JsonObject =
        JsonObject(
            content +
                (
                    "rules" to
                        JsonArray(
                            content.getValue("rules").jsonArray.map {
                                val rule = it.jsonObject
                                if (rule["id"] == JsonPrimitive("R2")) change(rule) else rule
                            },
                        )
                ),
        )

    @Test
    fun `le délai et la marge de R2 se lisent du pack de règles embarqué`() =
        runTest {
            assertEquals(
                OrderTiming(supplierLeadDays = 2, safetyDays = 7),
                OrderTimingReader.read(EmbeddedPacks.loader.load(EmbeddedPacks.RULES_ADVISOR)),
            )
        }

    @Test
    fun `une règle R2 absente, un paramètre absent ou négatif sont refusés au chargement`() {
        val withoutR2 =
            JsonObject(
                content + ("rules" to JsonArray(content.getValue("rules").jsonArray.filter { it.jsonObject["id"] != JsonPrimitive("R2") })),
            )
        assertEquals(
            listOf("rules : règle R2 absente"),
            assertFailsWith<InvalidPackException> { OrderTimingReader.read(pack(withoutR2)) }.errors,
        )
        val noSafety = withR2 { it.with("params.safetyDays", null) }
        assertEquals(
            listOf("rules[R2].params.safetyDays.value : absent"),
            assertFailsWith<InvalidPackException> { OrderTimingReader.read(pack(noSafety)) }.errors,
        )
        val negative = withR2 { it.with("params.supplierLeadDays.value", JsonPrimitive(-1)) }
        assertEquals(
            listOf("R2 : délai et marge positifs ou nuls attendus"),
            assertFailsWith<InvalidPackException> { OrderTimingReader.read(pack(negative)) }.errors,
        )
    }

    @Test
    fun `un pack qui n'est pas un pack de règles est refusé`() {
        assertFailsWith<IllegalArgumentException> { OrderTimingReader.read(Pack(PackType.Species, "c", "1.0.0", 2, content)) }
    }
}
