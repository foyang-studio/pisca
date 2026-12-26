package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.BatchEntity
import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.entity.FeedingUnitEntity

/** Lectures des lots, de leurs totaux et des unités de mesure. */
@Dao
public interface BatchDao {
    @Query("SELECT * FROM batch WHERE farmId = :farmId AND id = :batchId AND deletedAt IS NULL")
    public suspend fun batch(
        farmId: String,
        batchId: String,
    ): BatchEntity?

    @Query("SELECT * FROM batch WHERE farmId = :farmId AND deletedAt IS NULL ORDER BY seq")
    public suspend fun batches(farmId: String): List<BatchEntity>

    @Query("SELECT * FROM batch_totals WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun totals(
        farmId: String,
        batchId: String,
    ): BatchTotalsEntity?

    @Query("SELECT * FROM feeding_unit WHERE farmId = :farmId AND deletedAt IS NULL ORDER BY seq")
    public suspend fun units(farmId: String): List<FeedingUnitEntity>
}
