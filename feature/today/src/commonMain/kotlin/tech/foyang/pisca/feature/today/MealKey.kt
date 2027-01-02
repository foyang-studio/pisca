package tech.foyang.pisca.feature.today

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.TankId

/** Un repas à l'écran : le [rank]-ième du jour [date] dans le bac [tankId]. */
public data class MealKey(
    val tankId: TankId,
    val date: LocalDate,
    val rank: Int,
)
