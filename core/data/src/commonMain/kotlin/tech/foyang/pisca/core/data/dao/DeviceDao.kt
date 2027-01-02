package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import tech.foyang.pisca.core.data.entity.InstallationEntity
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity

/** Ce qui est propre à l'appareil : le `deviceId`, le compteur `seq` (ADR-006 §2) et la ferme active (ADR-015 §1). */
@Dao
public interface DeviceDao {
    @Query("SELECT * FROM installation WHERE id = 1")
    public suspend fun installation(): InstallationEntity?

    @Insert
    public suspend fun insert(installation: InstallationEntity)

    @Query("UPDATE installation SET activeFarmId = :farmId WHERE id = 1")
    public suspend fun activate(farmId: String)

    @Query("UPDATE installation SET deviceId = :deviceId WHERE id = 1")
    public suspend fun renew(deviceId: String)

    @Query("SELECT value FROM local_sequence WHERE name = :name")
    public suspend fun sequence(name: String): Long?

    @Upsert
    public suspend fun save(sequence: LocalSequenceEntity)
}
