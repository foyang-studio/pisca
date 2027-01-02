package tech.foyang.pisca.feature.today

import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.DayMeal
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.domain.today.TankDay

/** Un repas du jour, avec son bac et où il en est. */
internal data class MealLine(
    val key: MealKey,
    val tank: TankDay.Stocked,
    val meal: DayMeal,
    val moment: MealMoment,
)

/** Tous les repas du jour, dans l'ordre des heures, puis des bacs. */
internal fun FarmDay.lines(): List<MealLine> =
    tanks
        .filterIsInstance<TankDay.Stocked>()
        .flatMap { tank ->
            tank.plan.meals.map { meal ->
                MealLine(MealKey(tank.tank.id, readAt.date, meal.slot.rank), tank, meal, tank.moment(meal, readAt.time))
            }
        }.sortedBy { it.meal.planned.time }

/** Le repas [key], s'il est encore au plan de ce jour. */
internal fun FarmDay.line(key: MealKey): MealLine? = lines().find { it.key == key }

/** La quantité que porte le bouton : corrigée par l'éleveur, sinon proposée. */
internal fun DayEntry.quantity(
    day: FarmDay,
    line: MealLine,
): FeedQuantity? = adjusted[line.key] ?: day.offer(line.tank, line.meal)
