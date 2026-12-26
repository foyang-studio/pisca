package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** La lecture de la ferme active. Son écriture passe par `WriteScope.activateFarm` (ADR-015 §1). */
@Dao
public interface ActiveFarmDao {
    /** La ferme active enregistrée, suivie à chaque écriture ; `null` sans installation ni choix. */
    @Query("SELECT activeFarmId FROM installation WHERE id = 1")
    public fun activeFarmId(): Flow<String?>
}
