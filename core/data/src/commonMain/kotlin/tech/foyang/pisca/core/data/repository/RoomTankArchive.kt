package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.TankEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.tank.TankArchive
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId

public class RoomTankArchive(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : TankArchive {
    override suspend fun archived(farmId: FarmId): List<Tank> =
        db
            .tankDao()
            .tanks(farmId.value)
            .filter { it.archivedAt != null }
            .map { it.toTank() }

    override suspend fun archive(
        farmId: FarmId,
        tankId: TankId,
    ) {
        writer.write {
            val tank = anyTank(farmId, tankId.value)
            if (tank.archivedAt != null) return@write
            if (occupied(farmId, tank.id)) refuse(HusbandryRefusal.TankOccupied)
            if (db.activeTanks(farmId).size == 1) refuse(HusbandryRefusal.LastTank)
            save(tank, tank.copy(archivedAt = writtenAt))
        }
    }

    override suspend fun restore(
        farmId: FarmId,
        tankId: TankId,
    ) {
        writer.write {
            val tank = anyTank(farmId, tankId.value)
            if (tank.archivedAt != null) save(tank, tank.copy(archivedAt = null))
        }
    }

    private suspend fun WriteScope.save(
        before: TankEntity,
        after: TankEntity,
    ) {
        tankWrites.update(after)
        tankOutbox(before, after)
    }
}
