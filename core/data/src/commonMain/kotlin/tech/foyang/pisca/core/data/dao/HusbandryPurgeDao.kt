package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query

/**
 * Les événements d'élevage dans la purge d'une ferme (ENF-7.6). Joignable seulement depuis `RoomFarmPurge` (garde
 * `DataRulesTest`) ; ces événements s'effacent avant leur lot et leur unité, qu'ils citent.
 */
@Dao
public interface HusbandryPurgeDao {
    @Query("DELETE FROM meal_event WHERE farmId = :farmId")
    public suspend fun mealEvents(farmId: String)

    @Query("DELETE FROM appetite_event WHERE farmId = :farmId")
    public suspend fun appetiteEvents(farmId: String)

    @Query("DELETE FROM death_event WHERE farmId = :farmId")
    public suspend fun deathEvents(farmId: String)

    @Query("DELETE FROM sale_event WHERE farmId = :farmId")
    public suspend fun saleEvents(farmId: String)

    @Query("DELETE FROM weighing_event WHERE farmId = :farmId")
    public suspend fun weighingEvents(farmId: String)

    @Query("DELETE FROM count_event WHERE farmId = :farmId")
    public suspend fun countEvents(farmId: String)

    @Query("DELETE FROM stock_declaration_event WHERE farmId = :farmId")
    public suspend fun stockDeclarationEvents(farmId: String)

    @Query("DELETE FROM opening_cost_event WHERE farmId = :farmId")
    public suspend fun openingCostEvents(farmId: String)

    @Query("DELETE FROM unit_weight_event WHERE farmId = :farmId")
    public suspend fun unitWeightEvents(farmId: String)

    @Query("DELETE FROM closure_event WHERE farmId = :farmId")
    public suspend fun closureEvents(farmId: String)
}
