package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import tech.foyang.pisca.core.data.entity.TankEntity

/** Écritures des bacs, joignables seulement depuis `WriteScope` (garde `DataRulesTest`). */
@Dao
public interface TankWriteDao {
    @Insert
    public suspend fun insert(tank: TankEntity)
}
