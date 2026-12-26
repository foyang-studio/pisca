package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Update
import androidx.room3.Upsert
import tech.foyang.pisca.core.data.entity.BatchEntity
import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity

/** Écritures des lots, de leurs totaux et des unités, joignables seulement depuis `WriteScope`. */
@Dao
public interface BatchWriteDao {
    @Insert
    public suspend fun insert(batch: BatchEntity)

    @Insert
    public suspend fun insert(unit: FeedingUnitEntity)

    @Update
    public suspend fun update(unit: FeedingUnitEntity)

    @Upsert
    public suspend fun save(totals: BatchTotalsEntity)
}
