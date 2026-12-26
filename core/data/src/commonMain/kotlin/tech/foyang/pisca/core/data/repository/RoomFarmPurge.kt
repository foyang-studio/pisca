package tech.foyang.pisca.core.data.repository

import androidx.room3.withWriteTransaction
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.domain.farm.FarmPurge
import tech.foyang.pisca.core.model.FarmId

/**
 * Purge d'une ferme (ENF-7.6), en une transaction : ses bacs, ses liens, les contacts devenus orphelins, les
 * opérations d'outbox de la ferme et de ces contacts, puis la ferme. Seul effacement physique de la base (ADR-006 §1).
 * La propagation de la purge au serveur se décide en M6 (ADR-009).
 */
public class RoomFarmPurge(
    private val db: PiscaDatabase,
) : FarmPurge {
    override suspend fun purge(farmId: FarmId) {
        db.withWriteTransaction {
            val purge = db.purgeDao()
            purge.tanks(farmId.value)
            purge.links(farmId.value)
            purge.orphanParties()
            purge.orphanPartyOutbox()
            purge.outbox(OutboxScope.Farm(farmId).code)
            purge.farm(farmId.value)
            purge.deactivate(farmId.value)
        }
    }
}
