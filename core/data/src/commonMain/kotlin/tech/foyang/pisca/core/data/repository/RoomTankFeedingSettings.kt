package tech.foyang.pisca.core.data.repository

import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.TankFeedingEntity
import tech.foyang.pisca.core.data.write.ENTITY_PAYLOAD_VERSION
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.data.write.upsertOutbox
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode

public class RoomTankFeedingSettings(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : TankFeedingSettings {
    override suspend fun choices(
        farmId: FarmId,
        tankId: TankId,
    ): FeedingChoices = db.feedingChoices(farmId, tankId.value)

    override suspend fun save(
        farmId: FarmId,
        tankId: TankId,
        mode: FeedingMode,
        choices: FeedingChoices,
    ) {
        writer.write {
            val tank = activeTank(farmId, tankId.value)
            if (!choices.fits(mode)) refuse(HusbandryRefusal.IncompleteFeeding)
            val units = db.batchDao().units(farmId.value).map { it.id }
            val cited =
                choices.ownQuantities.values
                    .filterIsInstance<FeedQuantity.Units>()
                    .map { it.unitId }
            if (!units.containsAll(cited)) refuse(HusbandryRefusal.UnknownUnit)
            if (choices != db.feedingChoices(farmId, tank.id)) saveChoices(farmId, tank.id, choices)
            if (tank.feedingMode != mode.packId) {
                val changed = tank.copy(feedingMode = mode.packId)
                tankWrites.update(changed)
                tankOutbox(tank, changed)
            }
        }
    }
}

private const val FEEDING_ENTITY = "tank_feeding"

/** L'heure du repas que la quantité accompagne. */
private const val AT = "at"
private const val GRAMS = "g"
private const val HALF_UNITS = "halfUnits"
private const val UNIT = "unitId"

internal suspend fun PiscaDatabase.feedingChoices(
    farmId: FarmId,
    tankId: String,
): FeedingChoices = tankDao().feeding(farmId.value, tankId)?.toChoices() ?: FeedingChoices()

private suspend fun WriteScope.saveChoices(
    farmId: FarmId,
    tankId: String,
    choices: FeedingChoices,
) {
    val before = db.tankDao().feeding(farmId.value, tankId)
    val stamp = stamp()
    val times = JsonArray(choices.times.map { JsonPrimitive(it.toString()) })
    val quantities =
        JsonArray(
            choices.ownQuantities.entries
                .sortedBy { it.key }
                .map { (time, quantity) -> quantity.toJson(time) },
        )
    val entity =
        TankFeedingEntity(
            tankId = tankId,
            farmId = farmId.value,
            times = times.toString(),
            pace = choices.pace.code,
            rationTable = choices.table?.code,
            ownPct = choices.ownPct,
            ownQuantities = quantities.toString(),
            overReferenceEnabled = choices.overReference.enabled,
            overReferencePct = choices.overReference.overReferencePct?.toString(),
            overReferenceDays = choices.overReference.consecutiveDays,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
        )
    tankWrites.save(entity)
    upsertOutbox(OutboxScope.Farm(farmId), FEEDING_ENTITY, tankId, before?.payload(), entity.payload())
}

private fun TankFeedingEntity.payload(): JsonObject =
    buildJsonObject {
        put("v", ENTITY_PAYLOAD_VERSION)
        put("farmId", farmId)
        put("times", Json.parseToJsonElement(times))
        put("pace", pace)
        put("rationTable", rationTable)
        put("ownPct", ownPct)
        put("ownQuantities", Json.parseToJsonElement(ownQuantities))
        put("overReferenceEnabled", overReferenceEnabled)
        put("overReferencePct", overReferencePct)
        put("overReferenceDays", overReferenceDays)
        put("seq", seq)
    }

private fun TankFeedingEntity.toChoices(): FeedingChoices =
    FeedingChoices(
        times = Json.parseToJsonElement(times).jsonArray.map { LocalTime.parse(it.jsonPrimitive.content) },
        pace = paceOf(pace),
        table = rationTable?.let(::rationTableOf),
        ownPct = ownPct,
        ownQuantities = Json.parseToJsonElement(ownQuantities).jsonArray.associate { it.jsonObject.time(AT) to it.jsonObject.toQuantity() },
        overReference =
            OverReferenceSettings(
                enabled = overReferenceEnabled,
                overReferencePct = overReferencePct?.let { checkNotNull(ExactDecimal.parse(it)) },
                consecutiveDays = overReferenceDays,
            ),
    )

private fun FeedQuantity.toJson(time: LocalTime): JsonObject =
    buildJsonObject {
        put(AT, time.toString())
        when (val quantity = this@toJson) {
            is FeedQuantity.Grams -> {
                put(GRAMS, quantity.grams)
            }

            is FeedQuantity.Units -> {
                put(HALF_UNITS, quantity.halfUnits)
                put(UNIT, quantity.unitId)
            }
        }
    }

private fun JsonObject.time(key: String): LocalTime = LocalTime.parse(getValue(key).jsonPrimitive.content)

private fun JsonObject.toQuantity(): FeedQuantity =
    get(GRAMS)?.let { FeedQuantity.Grams(it.jsonPrimitive.long) }
        ?: FeedQuantity.Units(getValue(HALF_UNITS).jsonPrimitive.long, getValue(UNIT).jsonPrimitive.content)
