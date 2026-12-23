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
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankKind
import tech.foyang.pisca.core.model.TankShape

public class RoomTankRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : TankRepository {
    override suspend fun add(
        farmId: FarmId,
        name: String,
        kind: TankKind,
        shape: TankShape,
    ): Tank = writer.write { insertTank(farmId, name, kind, shape) }

    override suspend fun tanks(farmId: FarmId): List<Tank> = db.tankDao().tanks(farmId.value).map { it.toTank() }

    private fun TankEntity.toTank(): Tank {
        val shape =
            when (shape) {
                RECTANGULAR -> TankShape.Rectangular(checkNotNull(lengthCm), checkNotNull(widthCm), checkNotNull(waterDepthCm))
                ROUND -> TankShape.Round(checkNotNull(diameterCm), checkNotNull(waterDepthCm))
                KNOWN -> TankShape.Known(volumeLiters)
                else -> error("Forme de bac inconnue : $shape")
            }
        return Tank(TankId.of(id), FarmId.of(farmId), name, TankKind.of(kind), shape, volumeLiters)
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
    name: String,
    kind: TankKind,
    shape: TankShape,
): Tank {
    val problems = TankRules.problems(name, shape)
    if (problems.isNotEmpty()) throw InvalidTankException(problems)
    val tank = Tank(TankId.new(), farmId, name.trim(), kind, shape, TankRules.liters(shape))
    val stamp = stamp()
    tankWrites.insert(
        TankEntity(
            id = tank.id.value,
            farmId = farmId.value,
            name = tank.name,
            kind = kind.code,
            shape =
                when (shape) {
                    is TankShape.Rectangular -> RECTANGULAR
                    is TankShape.Round -> ROUND
                    is TankShape.Known -> KNOWN
                },
            lengthCm = (shape as? TankShape.Rectangular)?.lengthCm,
            widthCm = (shape as? TankShape.Rectangular)?.widthCm,
            diameterCm = (shape as? TankShape.Round)?.diameterCm,
            waterDepthCm = (shape as? TankShape.Rectangular)?.waterDepthCm ?: (shape as? TankShape.Round)?.waterDepthCm,
            volumeLiters = tank.volumeLiters,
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
                put("kind", kind.code)
                put("volumeLiters", tank.volumeLiters)
                put("seq", stamp.seq)
            },
    )
    return tank
}
