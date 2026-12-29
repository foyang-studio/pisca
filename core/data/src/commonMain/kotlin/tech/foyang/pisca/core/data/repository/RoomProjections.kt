package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.model.FarmId

/** La reconstruction des projections depuis les événements (ADR-006 §1), à la restauration d'une sauvegarde. */
public class RoomProjections(
    private val writer: LocalWriter,
) {
    public suspend fun rebuild(farmId: FarmId) {
        writer.write { rebuildTotals(farmId) }
    }
}
