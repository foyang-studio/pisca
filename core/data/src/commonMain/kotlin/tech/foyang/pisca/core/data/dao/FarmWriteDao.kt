package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Update
import tech.foyang.pisca.core.data.entity.FarmEntity

/** Écritures des fermes, joignables seulement depuis `WriteScope` (garde `DataRulesTest`). */
@Dao
public interface FarmWriteDao {
    @Insert
    public suspend fun insert(farm: FarmEntity)

    @Update
    public suspend fun update(farm: FarmEntity)
}
