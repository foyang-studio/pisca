package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId

/**
 * Un lot d'animaux d'une seule espèce dans un bac. Ce qui lui arrive ensuite s'écrit dans [HusbandryJournal].
 *
 * @property closedOn le jour de sa clôture, à l'heure de la ferme ; `null` tant qu'il est actif.
 * @property speciesId son pack espèce : celui de la ferme à sa création, et il n'en change plus. `null` si la ferme n'en avait pas.
 */
public data class Batch(
    val id: BatchId,
    val farmId: FarmId,
    val details: BatchDraft,
    val closedOn: LocalDate? = null,
    val speciesId: String? = null,
)
