package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.FarmId

/** Les lots en cours de la ferme : ceux qui ne sont pas clôturés. */
public suspend fun BatchRepository.currentBatches(farmId: FarmId): List<Batch> = batches(farmId).filter { it.closedOn == null }
