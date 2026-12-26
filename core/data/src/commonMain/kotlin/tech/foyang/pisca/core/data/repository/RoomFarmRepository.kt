package tech.foyang.pisca.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.FarmEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId

public class RoomFarmRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : FarmRepository {
    override suspend fun create(
        name: String?,
        countryCode: String,
        timeZone: String,
    ): Farm = writer.write { insertFarm(Farm(FarmId.new(), FarmRules.name(name), countryCode, timeZone)) }

    override suspend fun farm(farmId: FarmId): Farm? = db.farmDao().farm(farmId.value)?.toFarm()

    override fun observe(farmId: FarmId): Flow<Farm?> = db.farmDao().observeFarm(farmId.value).map { it?.toFarm() }

    override suspend fun farms(): List<Farm> = db.farmDao().farms().map { it.toFarm() }

    private fun FarmEntity.toFarm(): Farm = Farm(FarmId.of(farmId), name, countryCode, timeZone, speciesId, cycleStarted, measuringBoxGrams)
}

private const val FARM_ENTITY = "farm"
private const val FARM_PAYLOAD_VERSION = 1

/**
 * La ferme et sa ligne d'outbox, dans la transaction de l'appelant (création seule, ou accueil). Un
 * nom trop long est refusé ici aussi : aucun chemin d'écriture ne contourne [FarmRules].
 */
internal suspend fun WriteScope.insertFarm(farm: Farm): Farm {
    require(farm.name == FarmRules.name(farm.name) && FarmRules.nameFits(farm.name)) { "Nom de ferme non nettoyé ou trop long" }
    val stamp = stamp()
    val entity =
        FarmEntity(
            farmId = farm.id.value,
            name = farm.name,
            countryCode = farm.countryCode,
            timeZone = farm.timeZone,
            speciesId = farm.speciesId,
            cycleStarted = farm.cycleStarted,
            measuringBoxGrams = farm.measuringBoxGrams,
            recordedAt = stamp.recordedAt,
            seq = stamp.seq,
            deviceId = stamp.deviceId,
            source = stamp.source.code,
            importBatchId = null,
            deletedAt = null,
        )
    farmWrites.insert(entity)
    farmOutbox(entity)
    return farm
}

/** La ferme telle qu'elle est dans la base, pour le serveur : à la création comme à la correction. */
internal suspend fun WriteScope.farmOutbox(farm: FarmEntity) {
    outbox(
        scope = OutboxScope.Farm(FarmId.of(farm.farmId)),
        entityType = FARM_ENTITY,
        entityId = farm.farmId,
        kind = OutboxKind.UpsertEntity,
        payload =
            buildJsonObject {
                put("v", FARM_PAYLOAD_VERSION)
                put("farmId", farm.farmId)
                put("name", farm.name)
                put("countryCode", farm.countryCode)
                put("timeZone", farm.timeZone)
                put("speciesId", farm.speciesId)
                put("cycleStarted", farm.cycleStarted)
                put("measuringBoxGrams", farm.measuringBoxGrams)
                put("seq", farm.seq)
            },
    )
}
