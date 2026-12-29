package tech.foyang.pisca.core.data

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import tech.foyang.pisca.core.data.dao.ActiveFarmDao
import tech.foyang.pisca.core.data.dao.BatchDao
import tech.foyang.pisca.core.data.dao.BatchWriteDao
import tech.foyang.pisca.core.data.dao.DeviceDao
import tech.foyang.pisca.core.data.dao.FarmDao
import tech.foyang.pisca.core.data.dao.FarmWriteDao
import tech.foyang.pisca.core.data.dao.HusbandryDao
import tech.foyang.pisca.core.data.dao.HusbandryPurgeDao
import tech.foyang.pisca.core.data.dao.HusbandryWriteDao
import tech.foyang.pisca.core.data.dao.OutboxDao
import tech.foyang.pisca.core.data.dao.OutboxWriteDao
import tech.foyang.pisca.core.data.dao.PartyDao
import tech.foyang.pisca.core.data.dao.PartyWriteDao
import tech.foyang.pisca.core.data.dao.PurgeDao
import tech.foyang.pisca.core.data.dao.TankDao
import tech.foyang.pisca.core.data.dao.TankWriteDao
import tech.foyang.pisca.core.data.entity.AppetiteEventEntity
import tech.foyang.pisca.core.data.entity.BatchEntity
import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.entity.ClosureEventEntity
import tech.foyang.pisca.core.data.entity.CountEventEntity
import tech.foyang.pisca.core.data.entity.DeathEventEntity
import tech.foyang.pisca.core.data.entity.FarmEntity
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity
import tech.foyang.pisca.core.data.entity.InstallationEntity
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity
import tech.foyang.pisca.core.data.entity.MealEventEntity
import tech.foyang.pisca.core.data.entity.OpeningCostEventEntity
import tech.foyang.pisca.core.data.entity.OutboxEntity
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity
import tech.foyang.pisca.core.data.entity.SaleEventEntity
import tech.foyang.pisca.core.data.entity.StockDeclarationEventEntity
import tech.foyang.pisca.core.data.entity.TankEntity
import tech.foyang.pisca.core.data.entity.TankFeedingEntity
import tech.foyang.pisca.core.data.entity.UnitWeightEventEntity
import tech.foyang.pisca.core.data.entity.WeighingEventEntity

/**
 * La base locale, multi-fermes dès sa première version (ADR-006, ADR-009 §1, ADR-015 §1). Le schéma
 * est exporté dans `core/data/schemas/` ; aucun n'est encore publié (`tests.md` §2.5).
 */
@Database(
    entities = [
        FarmEntity::class,
        TankEntity::class,
        TankFeedingEntity::class,
        PartyEntity::class,
        PartyFarmEntity::class,
        OutboxEntity::class,
        LocalSequenceEntity::class,
        InstallationEntity::class,
        BatchEntity::class,
        BatchTotalsEntity::class,
        FeedingUnitEntity::class,
        MealEventEntity::class,
        AppetiteEventEntity::class,
        DeathEventEntity::class,
        SaleEventEntity::class,
        WeighingEventEntity::class,
        CountEventEntity::class,
        StockDeclarationEventEntity::class,
        OpeningCostEventEntity::class,
        UnitWeightEventEntity::class,
        ClosureEventEntity::class,
    ],
    version = PISCA_SCHEMA_VERSION,
    // Un schéma est figé dès qu'il entre dans main (ADR-006 §6) : tout changement prend le numéro suivant.
    // 2 : lots et événements d'élevage (M2). Des tables ajoutées, rien de modifié dans celles de M1.
    // 3 : réglages d'alimentation du bac ; la boîte de l'accueil devient une unité.
    // 4 : clôture d'un lot, archivage d'un bac.
    // 5 : table de ration facultative, nombre vendu estimé, espèce du lot, deux colonnes aux noms sans poisson.
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5, spec = MigrationTo5::class),
    ],
    exportSchema = true,
)
@ConstructedBy(PiscaDatabaseConstructor::class)
@Suppress("TooManyFunctions") // Room demande un accesseur par DAO, et lectures et écritures ont chacune le leur (ADR-009 §1).
public abstract class PiscaDatabase : RoomDatabase() {
    public abstract fun farmDao(): FarmDao

    public abstract fun partyDao(): PartyDao

    public abstract fun tankDao(): TankDao

    public abstract fun outboxDao(): OutboxDao

    public abstract fun batchDao(): BatchDao

    public abstract fun husbandryDao(): HusbandryDao

    public abstract fun activeFarmDao(): ActiveFarmDao

    // Écritures : joignables seulement depuis le paquet `write` et la purge (garde DataRulesTest).
    public abstract fun farmWriteDao(): FarmWriteDao

    public abstract fun partyWriteDao(): PartyWriteDao

    public abstract fun tankWriteDao(): TankWriteDao

    public abstract fun batchWriteDao(): BatchWriteDao

    public abstract fun husbandryWriteDao(): HusbandryWriteDao

    public abstract fun outboxWriteDao(): OutboxWriteDao

    public abstract fun deviceDao(): DeviceDao

    public abstract fun purgeDao(): PurgeDao

    public abstract fun husbandryPurgeDao(): HusbandryPurgeDao
}
