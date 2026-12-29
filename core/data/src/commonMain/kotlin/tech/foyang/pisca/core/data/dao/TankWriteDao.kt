package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Update
import androidx.room3.Upsert
import tech.foyang.pisca.core.data.entity.TankEntity
import tech.foyang.pisca.core.data.entity.TankFeedingEntity

/** Écritures des bacs, joignables seulement depuis `WriteScope` (garde `DataRulesTest`). */
@Dao
public interface TankWriteDao {
    @Insert
    public suspend fun insert(tank: TankEntity)

    @Update
    public suspend fun update(tank: TankEntity)

    @Upsert
    public suspend fun save(feeding: TankFeedingEntity)
}
