package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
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

/** Lectures des événements d'élevage, annulés et inverses compris : c'est l'appelant qui les trie et les apparie. */
@Dao
public interface HusbandryDao {
    @Query("SELECT * FROM meal_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun meals(
        farmId: String,
        batchId: String,
    ): List<MealEventEntity>

    @Query("SELECT * FROM appetite_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun appetites(
        farmId: String,
        batchId: String,
    ): List<AppetiteEventEntity>

    @Query("SELECT * FROM death_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun deaths(
        farmId: String,
        batchId: String,
    ): List<DeathEventEntity>

    @Query("SELECT * FROM sale_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun sales(
        farmId: String,
        batchId: String,
    ): List<SaleEventEntity>

    @Query("SELECT * FROM weighing_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun weighings(
        farmId: String,
        batchId: String,
    ): List<WeighingEventEntity>

    @Query("SELECT * FROM count_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun counts(
        farmId: String,
        batchId: String,
    ): List<CountEventEntity>

    @Query("SELECT * FROM stock_declaration_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun declarations(
        farmId: String,
        batchId: String,
    ): List<StockDeclarationEventEntity>

    @Query("SELECT * FROM opening_cost_event WHERE farmId = :farmId AND batchId = :batchId")
    public suspend fun openingCosts(
        farmId: String,
        batchId: String,
    ): List<OpeningCostEventEntity>

    /** Peu nombreuses : lues pour toute la ferme, elles disent aussi quels bacs sont libres. */
    @Query("SELECT * FROM closure_event WHERE farmId = :farmId ORDER BY seq")
    public suspend fun closures(farmId: String): List<ClosureEventEntity>

    @Query("SELECT * FROM unit_weight_event WHERE farmId = :farmId ORDER BY seq")
    public suspend fun unitWeights(farmId: String): List<UnitWeightEventEntity>
}
