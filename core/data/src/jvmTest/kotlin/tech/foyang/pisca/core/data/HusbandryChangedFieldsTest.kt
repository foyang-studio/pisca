package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.species.FeedingMode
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
                        "speciesId",
                        "stockedOn",
                        "stockedCount",
                        "stockedWeightG",
                        "unitPriceMinor",
                        "currency",
                        "targetWeightG",
                        "source",
                    ),
                    batch.changed(),
                )
                val unit = base.sent(farm.id, "feeding_unit").single()
                assertEquals(listOf("farmId", "name", "measuringBox", "inUse"), unit.changed())
                assertEquals(listOf("2", "2"), listOf(batch, unit).map { it.getValue("v").jsonPrimitive.content })
            }
        }

    @Test
    fun `corriger une unité ou les réglages d'un bac ne cite que ce qui change`() =
        runTest {
            with(HusbandryFixture.create()) {
                val unit = base.units.add(farm.id, "bol")
                base.units.rename(farm.id, unit.id, "boîte")
                base.units.setInUse(farm.id, unit.id, false)
                assertEquals(listOf(listOf("name"), listOf("inUse")), base.sent(farm.id, "feeding_unit").drop(1).map { it.changed() })

                val choices = FeedingChoices(times = listOf(LocalTime(7, 0)))
                val mode = tank.feedingMode
                base.feeding.save(farm.id, tank.id, mode, choices)
                base.feeding.save(farm.id, tank.id, mode, choices.copy(pace = FeedingPace.Economy))
                base.feeding.save(farm.id, tank.id, FeedingMode.OwnPercent, choices.copy(pace = FeedingPace.Economy, ownPct = 3.0))
                val sent = base.sent(farm.id, "tank_feeding").map { it.changed() }
                assertEquals(
                    listOf(
                        "farmId",
                        "times",
                        "pace",
                        "rationTable",
                        "ownPct",
                        "ownQuantities",
                        "overReferenceEnabled",
                        "overReferencePct",
                        "overReferenceDays",
                    ),
                    sent.first(),
                )
                assertEquals(listOf(listOf("pace"), listOf("ownPct")), sent.drop(1))
                assertEquals(listOf("feedingMode"), base.sent(farm.id, "tank").last().changed())
            }
        }

    @Test
    fun `peser la boîte ne cite que son poids sur la ferme`() =
        runTest {
            with(HusbandryFixture.create()) {
                val box = base.units.useMeasuringBox(farm.id)
                base.units.weigh(farm.id, UnitWeight(box.id.value, 180, LocalDateTime(HusbandryFixture.TODAY, LocalTime(6, 0))))
                assertEquals(listOf("measuringBoxGrams"), base.sent(farm.id, "farm").last().changed())
            }
        }
}
