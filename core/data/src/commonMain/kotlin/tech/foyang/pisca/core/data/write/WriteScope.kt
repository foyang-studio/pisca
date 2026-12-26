package tech.foyang.pisca.core.data.write

import kotlinx.serialization.json.JsonObject
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.dao.BatchWriteDao
import tech.foyang.pisca.core.data.dao.FarmWriteDao
import tech.foyang.pisca.core.data.dao.HusbandryWriteDao
import tech.foyang.pisca.core.data.dao.PartyWriteDao
import tech.foyang.pisca.core.data.dao.TankWriteDao
import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity
import tech.foyang.pisca.core.data.entity.OutboxEntity
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import kotlin.time.Instant

/**
 * Ce qu'une écriture peut faire dans sa transaction : tirer ses colonnes communes, écrire par les DAO
 * d'écriture et ajouter sa ligne d'outbox. Il n'existe qu'à l'intérieur de [LocalWriter.write] ;
 * une écriture sans ligne d'outbox y est refusée.
 */
public class WriteScope internal constructor(
    /** Pour les lectures dans la transaction ; les écritures passent par `farmWrites`, `tankWrites`, etc.. */
    public val db: PiscaDatabase,
    /** L'instant de la transaction : tout ce qu'elle écrit le partage. */
    public val now: Instant,
    private val deviceId: String,
) {
    internal var wrote: Boolean = false
        private set
    internal var outboxed: Boolean = false
        private set

    public val farmWrites: FarmWriteDao
        get() = db.farmWriteDao().also { wrote = true }

    public val partyWrites: PartyWriteDao
        get() = db.partyWriteDao().also { wrote = true }

    public val tankWrites: TankWriteDao
        get() = db.tankWriteDao().also { wrote = true }

    public val batchWrites: BatchWriteDao
        get() = db.batchWriteDao().also { wrote = true }

    public val husbandryWrites: HusbandryWriteDao
        get() = db.husbandryWriteDao().also { wrote = true }

    /** Enregistre une projection. Elle se reconstruit depuis les événements : elle ne part pas au serveur, sans ligne d'outbox. */
    public suspend fun saveTotals(totals: BatchTotalsEntity) {
        db.batchWriteDao().save(totals)
    }

    /**
     * Rend [farmId] active, dans la transaction de l'appelant. C'est un état de l'appareil, qui ne part
     * pas au serveur : aucune ligne d'outbox. L'installation existe déjà, [LocalWriter] l'a créée en
     * ouvrant la transaction.
     */
    public suspend fun activateFarm(farmId: FarmId) {
        db.deviceDao().activate(farmId.value)
    }

    /** L'instant de cette écriture, en millisecondes UTC : la date d'un effacement logique. */
    public val writtenAt: Long get() = now.toEpochMilliseconds()

    /** Colonnes communes ; `seq` est incrémenté dans la transaction et ne recule jamais. */
    public suspend fun stamp(source: RecordSource = RecordSource.Entry): Stamp =
        Stamp(recordedAt = now.toEpochMilliseconds(), seq = next(HISTORY), deviceId = deviceId, source = source)

    /**
     * La ligne d'outbox de cette écriture ; son `payload` porte la version de son schéma. Son `seq`
     * fixe l'ordre d'envoi : l'`opId`, pris sur l'horloge, se désordonne quand elle recule.
     */
    public suspend fun outbox(
        scope: OutboxScope,
        entityType: String,
        entityId: String,
        kind: OutboxKind,
        payload: JsonObject,
    ) {
        db.outboxWriteDao().insert(
            OutboxEntity(
                opId = PiscaId.at(now).value,
                seq = next(OUTBOX),
                scope = scope.code,
                entityType = entityType,
                entityId = entityId,
                kind = kind.code,
                payload = payload.toString(),
                occurredAt = now.toEpochMilliseconds(),
                attempts = 0,
                lastError = null,
                sentAt = null,
            ),
        )
        outboxed = true
    }

    private suspend fun next(name: String): Long {
        val value = (db.deviceDao().sequence(name) ?: 0L) + 1
        db.deviceDao().save(LocalSequenceEntity(name, value))
        return value
    }

    private companion object {
        const val HISTORY = "history"
        const val OUTBOX = "outbox"
    }
}
