package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import tech.foyang.pisca.core.data.entity.TankEntity

/** Lectures des bacs. Les écritures passent par [TankWriteDao], dans `LocalWriter.write`. */
@Dao
public interface TankDao {
    @Query("SELECT * FROM tank WHERE farmId = :farmId AND deletedAt IS NULL ORDER BY seq")
    public suspend fun tanks(farmId: String): List<TankEntity>

    @Query("SELECT * FROM tank WHERE farmId = :farmId AND deletedAt IS NULL ORDER BY seq")
    public fun observeTanks(farmId: String): Flow<List<TankEntity>>
}
