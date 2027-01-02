package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.husbandry.Batch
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
        val batch: Batch,
    ) : TankDay

    /**
     * Un lot est en cours. [plan] peut n'avoir aucun repas : un bac compté vide n'en a pas.
     *
     * @property proposed l'éleveur n'a rien réglé pour nourrir ce bac : la méthode et les heures sont celles de l'app, qui le dit.
     */
    public data class Stocked(
        override val tank: Tank,
        val species: SpeciesModel,
        val plan: DayPlan,
        val proposed: Boolean,
    ) : TankDay {
        /** Où en est [meal] à [now], heure de la ferme. */
        public fun moment(
            meal: DayMeal,
            now: LocalTime,
        ): MealMoment =
            when {
                meal.fed != null -> MealMoment.Fed
                meal.planned.time > now -> MealMoment.Upcoming
                secondsOf(now) >= endOf(meal) -> MealMoment.Unrecorded
                else -> MealMoment.Due
            }

        /**
         * La seconde du jour où [meal] passe à « pas encore noté » : l'heure du repas suivant. Le dernier du jour attend
         * autant qu'il y a eu entre le précédent et lui ; un repas seul, ou une attente qui dépasse minuit, tient la journée.
         */
        private fun endOf(meal: DayMeal): Int {
            val times = plan.meals.map { secondsOf(it.planned.time) }
            val own = secondsOf(meal.planned.time)
            val previous = times.lastOrNull { it < own }
            return times.firstOrNull { it > own } ?: if (previous == null) Int.MAX_VALUE else own + (own - previous)
        }

        private fun secondsOf(time: LocalTime): Int = time.toSecondOfDay()
    }
}
