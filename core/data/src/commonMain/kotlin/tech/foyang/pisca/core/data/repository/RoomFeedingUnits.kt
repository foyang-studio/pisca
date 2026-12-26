package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity
import tech.foyang.pisca.core.data.entity.UnitWeightEventEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource

public class RoomFeedingUnits(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : FeedingUnits {
    override suspend fun add(
        farmId: FarmId,
        name: String,
    ): FeedingUnit {
        val unit = FeedingUnit(PiscaId.new(), name.trim())
        require(unit.name.isNotEmpty()) { "une unité sans nom" }
        writer.write { insertUnit(farmId, unit) }
        return unit
    }

    override suspend fun units(farmId: FarmId): List<FeedingUnit> =
        db.batchDao().units(farmId.value).map { FeedingUnit(PiscaId.of(it.id), it.name) }

    override suspend fun weigh(
        farmId: FarmId,
        weight: UnitWeight,
    ): PiscaId =
        writer.write {
            if (db.batchDao().units(farmId.value).none { it.id == weight.unitId }) refuse(HusbandryRefusal.UnknownUnit)
            insertWeight(farmId, weight, reversesId = null)
        }

    override suspend fun reverseWeight(
        farmId: FarmId,
        weightId: PiscaId,
    ) {
        writer.write {
            val stored = db.standingWeights(farmId).find { it.id == weightId.value } ?: refuse(HusbandryRefusal.UnknownEvent)
            insertWeight(farmId, stored.toWeight(), reversesId = stored.id)
        }
    }

    override suspend fun weights(farmId: FarmId): List<UnitWeight> = db.standingWeights(farmId).map { it.toWeight() }

    private suspend fun WriteScope.insertUnit(
        farmId: FarmId,
        unit: FeedingUnit,
    ) {
        val stamp = stamp()
        batchWrites.insert(
            FeedingUnitEntity(
                id = unit.id.value,
                farmId = farmId.value,
                name = unit.name,
                recordedAt = stamp.recordedAt,
                seq = stamp.seq,
                deviceId = stamp.deviceId,
                source = stamp.source.code,
                importBatchId = null,
                deletedAt = null,
            ),
        )
        val payload =
            buildJsonObject {
                put("v", UNIT_PAYLOAD_VERSION)
                put("farmId", farmId.value)
                put("name", unit.name)
                put("seq", stamp.seq)
            }
        outbox(OutboxScope.Farm(farmId), UNIT_ENTITY, unit.id.value, OutboxKind.UpsertEntity, payload)
    }

    /** Le poids, puis les totaux des lots : les grammes de repas déjà donnés peuvent en dépendre. */
    private suspend fun WriteScope.insertWeight(
        farmId: FarmId,
        weight: UnitWeight,
        reversesId: String?,
    ): PiscaId {
        val id = PiscaId.at(now)
        val meta = eventMeta(farmId, EventOrigin(now, RecordSource.Entry, reversesId))
        val from = weight.effectiveFrom.toString()
        husbandryWrites.insert(
            UnitWeightEventEntity(id.value, farmId.value, weight.unitId, weight.fullG, from, weight.feedId, weight.appliesToPast, meta),
        )
        eventOutbox(farmId, UNIT_WEIGHT_EVENT, id.value, meta) {
            put("unitId", weight.unitId)
            put("fullG", weight.fullG)
            put("effectiveFrom", from)
            put("feedId", weight.feedId)
            put("appliesToPast", weight.appliesToPast)
        }
        rebuildTotals(farmId)
        return id
    }

    private companion object {
        const val UNIT_ENTITY = "feeding_unit"
        const val UNIT_WEIGHT_EVENT = "unit_weight_event"
        const val UNIT_PAYLOAD_VERSION = 1
    }
}
