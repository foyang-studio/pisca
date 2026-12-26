package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.TankEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.tank.InvalidTankException
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

public class RoomTankRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : TankRepository {
    override suspend fun add(
        farmId: FarmId,
        tank: TankDraft,
    ): Tank = writer.write { insertTank(farmId, tank) }

    override suspend fun tanks(farmId: FarmId): List<Tank> = db.tankDao().tanks(farmId.value).map { it.toTank() }

    private fun TankEntity.toTank(): Tank {
        val shape =
            when (shape) {
                RECTANGULAR -> TankShape.Rectangular(checkNotNull(lengthCm), checkNotNull(widthCm), checkNotNull(waterDepthCm))
                ROUND -> TankShape.Round(checkNotNull(diameterCm), checkNotNull(waterDepthCm))
                KNOWN -> TankShape.Known(volumeLiters)
                else -> error("Forme de bac inconnue : $shape")
            }
        val mode = checkNotNull(FeedingMode.of(feedingMode)) { "Mode d'alimentation inconnu : $feedingMode" }
        return Tank(TankId.of(id), FarmId.of(farmId), name, TankType.of(type), shape, volumeLiters, mode)
    }
}

private const val TANK_ENTITY = "tank"
private const val TANK_PAYLOAD_VERSION = 1
private const val RECTANGULAR = "rectangular"
private const val ROUND = "round"
private const val KNOWN = "known"

/**
 * Le bac et sa ligne d'outbox, dans la transaction de l'appelant. Le volume est calculé ici, une
 * fois : c'est la valeur que liront les moteurs (densité, eau). Un bac hors bornes lève
 * [InvalidTankException] avant toute écriture, et la transaction entière est annulée.
 */
internal suspend fun WriteScope.insertTank(
    farmId: FarmId,
    draft: TankDraft,
): Tank {
    val shape = draft.shape
    val problems = TankRules.problems(draft.name, shape)
    if (problems.isNotEmpty()) throw InvalidTankException(problems)
    val tank = Tank(TankId.new(), farmId, draft.name.trim(), draft.type, shape, TankRules.liters(shape), draft.feedingMode)
    val shapeCode =
        when (shape) {
            is TankShape.Rectangular -> RECTANGULAR
            is TankShape.Round -> ROUND
            is TankShape.Known -> KNOWN
        }
    val lengthCm = (shape as? TankShape.Rectangular)?.lengthCm
    val widthCm = (shape as? TankShape.Rectangular)?.widthCm
    val diameterCm = (shape as? TankShape.Round)?.diameterCm
    val waterDepthCm = (shape as? TankShape.Rectangular)?.waterDepthCm ?: (shape as? TankShape.Round)?.waterDepthCm
    val stamp = stamp()
    tankWrites.insert(
        TankEntity(
            id = tank.id.value,
            farmId = farmId.value,
            name = tank.name,
            type = tank.type.code,
            shape = shapeCode,
            lengthCm = lengthCm,
            widthCm = widthCm,
            diameterCm = diameterCm,
            waterDepthCm = waterDepthCm,
            volumeLiters = tank.volumeLiters,
            feedingMode = tank.feedingMode.packId,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
        ),
    )
    outbox(
        scope = OutboxScope.Farm(farmId),
        entityType = TANK_ENTITY,
        entityId = tank.id.value,
        kind = OutboxKind.UpsertEntity,
        payload =
            buildJsonObject {
                put("v", TANK_PAYLOAD_VERSION)
                put("farmId", farmId.value)
                put("name", tank.name)
                put("type", tank.type.code)
                put("shape", shapeCode)
                put("lengthCm", lengthCm)
                put("widthCm", widthCm)
                put("diameterCm", diameterCm)
                put("waterDepthCm", waterDepthCm)
                put("volumeLiters", tank.volumeLiters)
                put("feedingMode", tank.feedingMode.packId)
                put("seq", stamp.seq)
            },
    )
    return tank
}
