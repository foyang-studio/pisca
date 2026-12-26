package tech.foyang.pisca.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.TankEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.FeedingChoices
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

    override fun observe(farmId: FarmId): Flow<List<Tank>> =
        db.tankDao().observeTanks(farmId.value).map { rows -> rows.map { it.toTank() } }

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
    if (!FeedingChoices().fits(draft.feedingMode)) refuse(HusbandryRefusal.IncompleteFeeding)
    val problems = TankRules.problems(draft.name, draft.shape)
    if (problems.isNotEmpty()) throw InvalidTankException(problems)
    val tank =
        Tank(TankId.new(), farmId, draft.name.trim(), draft.type, draft.shape, TankRules.liters(draft.shape), draft.feedingMode)
    val stamp = stamp()
    val entity =
        TankEntity(
            id = tank.id.value,
            farmId = farmId.value,
            name = tank.name,
            type = tank.type.code,
            shape = KNOWN,
            lengthCm = null,
            widthCm = null,
            diameterCm = null,
            waterDepthCm = null,
            volumeLiters = tank.volumeLiters,
            feedingMode = tank.feedingMode.packId,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
        ).withShape(draft.shape)
    tankWrites.insert(entity)
    tankOutbox(entity)
    return tank
}

/** Le bac [tank] décrit par [draft]. Son identifiant, son rang et sa date de création ne changent pas. */
internal fun corrected(
    tank: TankEntity,
    draft: TankDraft,
): TankEntity {
    val problems = TankRules.problems(draft.name, draft.shape)
    if (problems.isNotEmpty()) throw InvalidTankException(problems)
    return tank
        .copy(name = draft.name.trim(), type = draft.type.code, feedingMode = draft.feedingMode.packId)
        .withShape(draft.shape)
}

/** Les colonnes de la forme, et le volume qu'elle donne. */
private fun TankEntity.withShape(shape: TankShape): TankEntity =
    copy(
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
        volumeLiters = TankRules.liters(shape),
    )

/** Le bac tel qu'il est dans la base, pour le serveur ; `deletedAt` n'y figure que s'il est retiré. */
internal suspend fun WriteScope.tankOutbox(tank: TankEntity) {
    outbox(
        scope = OutboxScope.Farm(FarmId.of(tank.farmId)),
        entityType = TANK_ENTITY,
        entityId = tank.id,
        kind = OutboxKind.UpsertEntity,
        payload =
            buildJsonObject {
                put("v", TANK_PAYLOAD_VERSION)
                put("farmId", tank.farmId)
                put("name", tank.name)
                put("type", tank.type)
                put("shape", tank.shape)
                put("lengthCm", tank.lengthCm)
                put("widthCm", tank.widthCm)
                put("diameterCm", tank.diameterCm)
                put("waterDepthCm", tank.waterDepthCm)
                put("volumeLiters", tank.volumeLiters)
                put("feedingMode", tank.feedingMode)
                put("seq", tank.seq)
                tank.deletedAt?.let { put("deletedAt", it) }
            },
    )
}
