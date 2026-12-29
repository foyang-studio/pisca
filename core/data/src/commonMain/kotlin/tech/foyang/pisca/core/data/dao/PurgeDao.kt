package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query

/**
 * La purge d'une ferme (ENF-7.6), seul effacement physique de la base (ADR-006 §1). Joignable
 * seulement depuis `RoomFarmPurge` (garde `DataRulesTest`).
 */
@Dao
public interface PurgeDao {
    @Query("DELETE FROM farm WHERE farmId = :farmId")
    public suspend fun farm(farmId: String)

    /** Les bacs de la ferme partent avec elle. */
    @Query("DELETE FROM tank WHERE farmId = :farmId")
    public suspend fun tanks(farmId: String)

    @Query("DELETE FROM tank_feeding WHERE farmId = :farmId")
    public suspend fun tankFeedings(farmId: String)

    @Query("DELETE FROM batch_totals WHERE farmId = :farmId")
    public suspend fun batchTotals(farmId: String)

    @Query("DELETE FROM batch WHERE farmId = :farmId")
    public suspend fun batches(farmId: String)

    @Query("DELETE FROM feeding_unit WHERE farmId = :farmId")
    public suspend fun feedingUnits(farmId: String)

    /** Les liens de la ferme partent avec elle. */
    @Query("DELETE FROM party_farm WHERE farmId = :farmId")
    public suspend fun links(farmId: String)

    /** Un contact lié à aucune ferme est supprimé (ADR-015 §1). */
    @Query("DELETE FROM party WHERE NOT EXISTS (SELECT 1 FROM party_farm WHERE party_farm.partyId = party.id)")
    public suspend fun orphanParties()

    /**
     * Une ferme purgée n'est plus active. L'écriture touche `installation`, la table que lit la ferme
     * active publiée : son état passe à « aucune » sans attendre une relance.
     */
    @Query("UPDATE installation SET activeFarmId = NULL WHERE activeFarmId = :farmId")
    public suspend fun deactivate(farmId: String)

    /** Les opérations d'une ferme supprimée ne partent jamais. */
    @Query("DELETE FROM outbox WHERE scope = :scope")
    public suspend fun outbox(scope: String)

    /** Les opérations d'un contact supprimé ne partent jamais. */
    @Query("DELETE FROM outbox WHERE scope = 'account' AND entityType = 'party' AND entityId NOT IN (SELECT id FROM party)")
    public suspend fun orphanPartyOutbox()
}
