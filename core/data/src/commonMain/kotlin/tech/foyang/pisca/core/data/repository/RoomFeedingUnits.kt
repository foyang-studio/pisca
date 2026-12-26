package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId

public class RoomFeedingUnits(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : FeedingUnits {
    override suspend fun add(
        farmId: FarmId,
        name: String,
    ): FeedingUnit {
        val unit = FeedingUnit(PiscaId.new(), cleaned(name))
        writer.write { insertUnit(farmId, unit) }
        return unit
    }

    override suspend fun rename(
        farmId: FarmId,
        unitId: PiscaId,
        name: String,
    ) {
        val clean = cleaned(name)
        writer.write {
            val unit = db.batchDao().units(farmId.value).find { it.id == unitId.value } ?: refuse(HusbandryRefusal.UnknownUnit)
            updateUnit(farmId, unit, unit.copy(name = clean))
        }
    }

    override suspend fun useMeasuringBox(farmId: FarmId): FeedingUnit =
        writer.write { measuringBox(farmId).also { alignFarmBox(farmId, it.id) } }.toUnit()

    override suspend fun setInUse(
        farmId: FarmId,
        unitId: PiscaId,
        inUse: Boolean,
    ) {
        writer.write {
            val unit = db.batchDao().units(farmId.value).find { it.id == unitId.value } ?: refuse(HusbandryRefusal.UnknownUnit)
            updateUnit(farmId, unit, unit.copy(inUse = inUse))
            alignFarmBox(farmId, unit.id)
        }
    }

    override suspend fun units(farmId: FarmId): List<FeedingUnit> {
        val stored = db.batchDao().units(farmId.value)
        val box = db.farmDao().farm(farmId.value)?.measuringBoxGrams
        val units =
            if (box == null || stored.any { it.measuringBox }) {
                stored
            } else {
                writer.write { weighMeasuringBox(farmId, box) }
                db.batchDao().units(farmId.value)
            }
        return units.map { it.toUnit() }
    }

    override suspend fun weigh(
        farmId: FarmId,
        weight: UnitWeight,
    ): PiscaId {
        require(weight.fullG <= Int.MAX_VALUE) { "poids d'unité trop grand : ${weight.fullG}" }
        return writer.write {
            if (db.batchDao().units(farmId.value).none { it.id == weight.unitId }) refuse(HusbandryRefusal.UnknownUnit)
            insertWeight(farmId, weight).also { alignFarmBox(farmId, weight.unitId) }
        }
    }

    override suspend fun reverseWeight(
        farmId: FarmId,
        weightId: PiscaId,
    ) {
        writer.write {
            val stored = db.standingWeights(farmId).find { it.id == weightId.value } ?: refuse(HusbandryRefusal.UnknownEvent)
            insertWeight(farmId, stored.toWeight(), reversesId = stored.id)
            alignFarmBox(farmId, stored.unitId)
        }
    }

    override suspend fun weights(farmId: FarmId): List<UnitWeight> = db.standingWeights(farmId).map { it.toWeight() }

    private fun FeedingUnitEntity.toUnit() = FeedingUnit(PiscaId.of(id), name, measuringBox, inUse)

    private fun cleaned(name: String): String = name.trim().also { require(it.isNotEmpty()) { "une unité sans nom" } }
}
