package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.model.FarmId
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Les entités de l'élevage disent aussi ce que chaque ligne d'outbox change (ADR-009 §1). Les noms sont écrits en toutes
 * lettres : ce sont ceux du format.
 */
class HusbandryChangedFieldsTest {
    /** Les lignes d'une nature d'entité, dans l'ordre d'envoi. */
    private suspend fun TestBase.sent(
        farmId: FarmId,
        type: String,
    ): List<JsonObject> =
        db
            .outboxDao()
            .forScope("farm:${farmId.value}")
            .filter { it.entityType == type }
            .map { Json.parseToJsonElement(it.payload).jsonObject }

    private fun JsonObject.changed() = getValue("changedFields").jsonArray.map { it.jsonPrimitive.content }

    @Test
    fun `un lot et une unité citent tous leurs champs à leur création`() =
        runTest {
            with(HusbandryFixture.create()) {
                start()
                base.units.add(farm.id, "bol")
                val batch = base.sent(farm.id, "batch").single()
                assertEquals(
                    listOf(
                        "farmId",
                        "tankId",
                        "stockedOn",
                        "stockedCount",
                        "stockedWeightG",
                        "fingerlingPriceMinor",
                        "currency",
                        "targetWeightG",
                        "source",
                    ),
                    batch.changed(),
                )
                val unit = base.sent(farm.id, "feeding_unit").single()
                assertEquals(listOf("farmId", "name"), unit.changed())
                assertEquals(listOf("2", "2"), listOf(batch, unit).map { it.getValue("v").jsonPrimitive.content })
            }
        }
}
