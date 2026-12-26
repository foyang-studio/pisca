package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** Une récolte ou une grosse vente prévue (CA-24.1) ; [time] est `null` tant que l'heure n'est pas connue. */
public data class PlannedHarvest(
    val date: LocalDate,
    val time: LocalTime? = null,
)
