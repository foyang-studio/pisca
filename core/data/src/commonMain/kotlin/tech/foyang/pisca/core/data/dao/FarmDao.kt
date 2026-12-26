package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import tech.foyang.pisca.core.data.entity.FarmEntity

/** Lectures des fermes. Les écritures passent par [FarmWriteDao], dans `LocalWriter.write`. */
@Dao
public interface FarmDao {
    @Query("SELECT * FROM farm WHERE farmId = :farmId AND deletedAt IS NULL")
    public suspend fun farm(farmId: String): FarmEntity?

    @Query("SELECT * FROM farm WHERE farmId = :farmId AND deletedAt IS NULL")
    public fun observeFarm(farmId: String): Flow<FarmEntity?>

    /** Le sélecteur de fermes : seule lecture qui traverse les fermes (exemption de la garde). */
    @Query("SELECT * FROM farm WHERE deletedAt IS NULL ORDER BY seq")
    public suspend fun farms(): List<FarmEntity>
}
