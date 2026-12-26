package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import kotlin.time.Instant

/**
 * Un événement enregistré. [date] est le jour du geste à l'heure de la ferme au moment de la saisie : il ne change pas
 * si le fuseau change ensuite. [reversed] : une correction l'a annulé, il ne compte plus.
 */
public data class HusbandryEvent(
    val id: PiscaId,
    val entry: HusbandryEntry,
    val at: Instant,
    val date: LocalDate,
    val source: RecordSource,
    val reversed: Boolean,
)
