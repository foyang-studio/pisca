package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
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
) {
    /** Le jour du cycle à [today] : 0 le jour de la mise en bac, et aussi si l'horloge a reculé avant elle. */
    public fun dayOn(today: LocalDate): Int = details.stockedOn.daysUntil(today).coerceAtLeast(0)
}
