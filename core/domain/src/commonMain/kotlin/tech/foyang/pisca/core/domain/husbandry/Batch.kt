package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId

/** Un lot de poissons dans un bac. Ce qui lui arrive ensuite s'écrit dans [HusbandryJournal]. */
public data class Batch(
    val id: BatchId,
    val farmId: FarmId,
    val details: BatchDraft,
)
