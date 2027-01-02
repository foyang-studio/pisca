package tech.foyang.pisca.core.domain.feeding

import kotlinx.datetime.LocalTime

/** Une heure de repas et, avec « Mes quantités », ce qu'il reçoit : des grammes ou des demi-unités ; `null` tant que ce n'est pas dit. */
public data class MealEntry(
    val time: LocalTime,
    val amount: Long? = null,
)
