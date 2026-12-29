package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import tech.foyang.pisca.core.data.entity.AppetiteEventEntity
import tech.foyang.pisca.core.data.entity.ClosureEventEntity
import tech.foyang.pisca.core.data.entity.CountEventEntity
import tech.foyang.pisca.core.data.entity.DeathEventEntity
import tech.foyang.pisca.core.data.entity.MealEventEntity
import tech.foyang.pisca.core.data.entity.OpeningCostEventEntity
import tech.foyang.pisca.core.data.entity.SaleEventEntity
import tech.foyang.pisca.core.data.entity.StockDeclarationEventEntity
import tech.foyang.pisca.core.data.entity.UnitWeightEventEntity
import tech.foyang.pisca.core.data.entity.WeighingEventEntity

/** Écritures des événements d'élevage, joignables seulement depuis `WriteScope` : des ajouts, rien d'autre (ADR-006 §1). */
@Dao
public interface HusbandryWriteDao {
    @Insert
    public suspend fun insert(event: MealEventEntity)

    @Insert
    public suspend fun insert(event: AppetiteEventEntity)

    @Insert
    public suspend fun insert(event: DeathEventEntity)

    @Insert
    public suspend fun insert(event: SaleEventEntity)

    @Insert
    public suspend fun insert(event: WeighingEventEntity)

    @Insert
    public suspend fun insert(event: CountEventEntity)

    @Insert
    public suspend fun insert(event: StockDeclarationEventEntity)

    @Insert
    public suspend fun insert(event: OpeningCostEventEntity)

    @Insert
    public suspend fun insert(event: UnitWeightEventEntity)

    @Insert
    public suspend fun insert(event: ClosureEventEntity)
}
