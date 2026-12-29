package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.entity.BatchTotalsEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.model.FarmId

/** La reconstruction des projections depuis les événements (ADR-006 §1), à la restauration d'une sauvegarde. */
public class RoomProjections(
    private val writer: LocalWriter,
) {
    /** Recalcule les totaux des lots de la ferme, et rend le nombre de lots dont ils ont changé. */
    public suspend fun rebuild(farmId: FarmId): Int =
        writer.write {
            val before = totals(farmId)
            rebuildTotals(farmId)
            before.zip(totals(farmId)).count { (old, new) -> old != new }
        }

    private suspend fun WriteScope.totals(farmId: FarmId): List<BatchTotalsEntity?> =
        db.batchDao().batches(farmId.value).map { db.batchDao().totals(farmId.value, it.id) }
}
