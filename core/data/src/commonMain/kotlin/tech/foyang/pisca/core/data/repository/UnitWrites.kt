package tech.foyang.pisca.core.data.repository

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity
import tech.foyang.pisca.core.data.entity.UnitWeightEventEntity
import tech.foyang.pisca.core.data.write.ENTITY_PAYLOAD_VERSION
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.data.write.upsertOutbox
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource

private const val UNIT_ENTITY = "feeding_unit"
private const val UNIT_WEIGHT_EVENT = "unit_weight_event"

internal suspend fun WriteScope.insertUnit(
    farmId: FarmId,
    unit: FeedingUnit,
): FeedingUnitEntity {
    val stamp = stamp()
    val entity =
        FeedingUnitEntity(
            id = unit.id.value,
            farmId = farmId.value,
            name = unit.name,
            measuringBox = unit.measuringBox,
            inUse = unit.inUse,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
        )
    batchWrites.insert(entity)
    unitOutbox(farmId, before = null, after = entity)
    return entity
}

/** Écrit [unit] si elle diffère de [before], avec sa ligne d'outbox. */
internal suspend fun WriteScope.updateUnit(
    farmId: FarmId,
    before: FeedingUnitEntity,
    unit: FeedingUnitEntity,
) {
    if (unit == before) return
    batchWrites.update(unit)
    unitOutbox(farmId, before, unit)
}

private suspend fun WriteScope.unitOutbox(
    farmId: FarmId,
    before: FeedingUnitEntity?,
    after: FeedingUnitEntity,
) {
    upsertOutbox(OutboxScope.Farm(farmId), UNIT_ENTITY, after.id, before?.payload(), after.payload())
}

private fun FeedingUnitEntity.payload(): JsonObject =
    buildJsonObject {
        put("v", ENTITY_PAYLOAD_VERSION)
        put("farmId", farmId)
        put("name", name)
        put("measuringBox", measuringBox)
        put("inUse", inUse)
        put("seq", seq)
    }

/** Le poids, puis les totaux des lots : les grammes de repas déjà donnés peuvent en dépendre. */
internal suspend fun WriteScope.insertWeight(
    farmId: FarmId,
    weight: UnitWeight,
    reversesId: String? = null,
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

/** La boîte de l'accueil, créée si la ferme n'en a pas, reprise si l'éleveur ne s'en servait plus. */
internal suspend fun WriteScope.measuringBox(farmId: FarmId): FeedingUnitEntity {
    val box =
        db.batchDao().units(farmId.value).find { it.measuringBox }
            ?: return insertUnit(farmId, FeedingUnit(PiscaId.new(), name = null, measuringBox = true))
    return box.copy(inUse = true).also { updateUnit(farmId, box, it) }
}

/** La ferme n'a plus de boîte : l'unité et ses poids restent, des repas passés s'en servent. */
internal suspend fun WriteScope.retireMeasuringBox(farmId: FarmId) {
    val box = db.batchDao().units(farmId.value).find { it.measuringBox } ?: return
    updateUnit(farmId, box, box.copy(inUse = false))
}

/**
 * La boîte de l'accueil (US-03) est une unité comme une autre : son poids de ferme, [grams], devient un poids d'unité. Il
 * vaut à partir de maintenant ; les repas déjà donnés gardent le leur (CA-29.3). Sans changement, rien n'est écrit.
 */
internal suspend fun WriteScope.weighMeasuringBox(
    farmId: FarmId,
    grams: Int,
) {
    val box = measuringBox(farmId)
    val latest = latestWeight(farmId, box.id)
    if (latest?.fullG == grams.toLong()) return
    val today = now.toLocalDateTime(TimeZone.of(zoneOf(farmId)))
    // Jamais avant le poids précédent : après un recul de l'horloge, c'est encore le dernier saisi qui vaut.
    insertWeight(farmId, UnitWeight(box.id, grams.toLong(), latest?.let { maxOf(it.effectiveFrom, today) } ?: today))
}

/** L'inverse : le poids de la boîte se lit aussi sur la ferme, `null` si elle n'est pas pesée ou ne sert plus. */
internal suspend fun WriteScope.alignFarmBox(
    farmId: FarmId,
    unitId: String,
) {
    val box = db.batchDao().units(farmId.value).find { it.id == unitId && it.measuringBox } ?: return
    val farm = checkNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }
    val aligned = farm.copy(measuringBoxGrams = if (box.inUse) latestWeight(farmId, unitId)?.fullG?.toInt() else null)
    if (aligned == farm) return
    farmWrites.update(aligned)
    farmOutbox(farm, aligned)
}

/** Le poids général de l'unité, sans aliment particulier : le dernier par date d'effet, comme le lit `UnitWeights`. */
private suspend fun WriteScope.latestWeight(
    farmId: FarmId,
    unitId: String,
): UnitWeight? =
    db
        .standingWeights(farmId)
        .map { it.toWeight() }
        .filter { it.unitId == unitId && it.feedId == null }
        .sortedBy { it.effectiveFrom }
        .lastOrNull()
