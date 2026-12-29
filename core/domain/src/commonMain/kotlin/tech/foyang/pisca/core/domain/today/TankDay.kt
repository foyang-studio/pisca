package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.husbandry.DayMeal
import tech.foyang.pisca.core.domain.husbandry.DayPlan
import tech.foyang.pisca.core.domain.stocking.SpeciesModel
import tech.foyang.pisca.core.model.Tank

/** La journée d'un bac de la ferme : elle dit toujours pourquoi elle n'a pas de repas. */
public sealed interface TankDay {
    public val tank: Tank

    /** Aucun lot en cours dans ce bac. */
    public data class Empty(
        override val tank: Tank,
    ) : TankDay

    /** Un lot est en cours, mais aucun pack ne connaît son espèce : l'app ne propose aucun repas. */
    public data class UnknownSpecies(
        override val tank: Tank,
    ) : TankDay

    /** Un lot est en cours. [plan] peut n'avoir aucun repas : un bac compté vide n'en a pas. */
    public data class Stocked(
        override val tank: Tank,
        val species: SpeciesModel,
        val plan: DayPlan,
    ) : TankDay {
        /** Où en est [meal] à [now], heure de la ferme. */
        public fun moment(
            meal: DayMeal,
            now: LocalTime,
        ): MealMoment {
            val next = plan.meals.getOrNull(meal.slot.rank)
            return when {
                meal.fed != null -> MealMoment.Fed
                meal.planned.time > now -> MealMoment.Upcoming
                next != null && next.planned.time <= now -> MealMoment.Late
                else -> MealMoment.Due
            }
        }
    }
}
