package tech.foyang.pisca.core.domain.tank

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.Batch

/**
 * Le lot en cours d'un bac, tel qu'il est aujourd'hui.
 *
 * @property today le jour de la ferme où il a été lu.
 * @property day le jour du cycle : 0 le jour de la mise en bac, et aussi si l'horloge a reculé avant elle.
 * @property speciesNames le nom de l'espèce par code de langue ; vide si aucun pack ne la connaît.
 * @property stock `null` si aucun pack ne connaît l'espèce : sans son modèle, rien n'est estimé.
 */
public data class CurrentBatch(
    val batch: Batch,
    val today: LocalDate,
    val day: Int,
    val speciesNames: Map<String, String>,
    val stock: StockReading?,
)
