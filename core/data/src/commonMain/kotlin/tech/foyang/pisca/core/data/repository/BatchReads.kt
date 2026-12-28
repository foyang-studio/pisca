package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.ClosureEventEntity
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.model.FarmId
import kotlin.time.Instant

/** Les lots de la ferme, chacun avec le jour de sa clôture s'il en a une en vigueur. */
internal suspend fun PiscaDatabase.batchesOf(farmId: FarmId): List<Batch> {
    val closures = standingClosures(farmId)
    return batchDao().batches(farmId.value).map { row -> row.toBatch().closedBy(closures[row.id]) }
}

/** Les clôtures en vigueur, par lot : une réouverture les annule. */
private suspend fun PiscaDatabase.standingClosures(farmId: FarmId): Map<String, ClosureEventEntity> {
    val rows = husbandryDao().closures(farmId.value)
    val reversed = rows.mapNotNull { it.meta.reversesId }.toSet()
    return rows.filter { it.meta.reversesId == null && it.id !in reversed }.associateBy { it.batchId }
}

private fun Batch.closedBy(closure: ClosureEventEntity?): Batch =
    copy(closedOn = closure?.meta?.let { localDate(Instant.fromEpochMilliseconds(it.occurredAt), it.zoneId) })
