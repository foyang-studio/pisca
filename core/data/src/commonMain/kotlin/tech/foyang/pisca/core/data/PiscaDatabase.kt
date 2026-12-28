package tech.foyang.pisca.core.data

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import tech.foyang.pisca.core.data.dao.ActiveFarmDao
import tech.foyang.pisca.core.data.dao.DeviceDao
import tech.foyang.pisca.core.data.dao.FarmDao
import tech.foyang.pisca.core.data.dao.FarmWriteDao
import tech.foyang.pisca.core.data.dao.OutboxDao
import tech.foyang.pisca.core.data.dao.OutboxWriteDao
import tech.foyang.pisca.core.data.dao.PartyDao
import tech.foyang.pisca.core.data.dao.PartyWriteDao
import tech.foyang.pisca.core.data.dao.PurgeDao
import tech.foyang.pisca.core.data.dao.TankDao
import tech.foyang.pisca.core.data.dao.TankWriteDao
import tech.foyang.pisca.core.data.entity.FarmEntity
import tech.foyang.pisca.core.data.entity.InstallationEntity
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity
import tech.foyang.pisca.core.data.entity.OutboxEntity
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity
import tech.foyang.pisca.core.data.entity.TankEntity

/**
 * La base locale, multi-fermes dès sa première version (ADR-006, ADR-009 §1, ADR-015 §1). Le schéma
 * est exporté dans `core/data/schemas/` ; aucun n'est encore publié (`tests.md` §2.5).
 */
@Database(
    entities = [
        FarmEntity::class,
        TankEntity::class,
        PartyEntity::class,
        PartyFarmEntity::class,
        OutboxEntity::class,
        LocalSequenceEntity::class,
        InstallationEntity::class,
    ],
    version = PISCA_SCHEMA_VERSION,
    exportSchema = true,
)
@ConstructedBy(PiscaDatabaseConstructor::class)
public abstract class PiscaDatabase : RoomDatabase() {
    public abstract fun farmDao(): FarmDao

    public abstract fun partyDao(): PartyDao

    public abstract fun tankDao(): TankDao

    public abstract fun outboxDao(): OutboxDao

    public abstract fun activeFarmDao(): ActiveFarmDao

    // Écritures : joignables seulement depuis le paquet `write` et la purge (garde DataRulesTest).
    public abstract fun farmWriteDao(): FarmWriteDao

    public abstract fun partyWriteDao(): PartyWriteDao

    public abstract fun tankWriteDao(): TankWriteDao

    public abstract fun outboxWriteDao(): OutboxWriteDao

    public abstract fun deviceDao(): DeviceDao

    public abstract fun purgeDao(): PurgeDao
}
