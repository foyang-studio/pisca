package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId

/**
 * Un lot de poissons dans un bac. Ce qui lui arrive ensuite s'écrit dans [HusbandryJournal].
 *
 * @property closedOn le jour de sa clôture, à l'heure de la ferme ; `null` tant qu'il est actif.
 */
public data class Batch(
    val id: BatchId,
    val farmId: FarmId,
    val details: BatchDraft,
    val closedOn: LocalDate? = null,
)
