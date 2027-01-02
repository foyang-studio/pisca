package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.domain.engine.Reading
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.domain.husbandry.DayMeal
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.math.roundToLong

/**
 * La journée d'une ferme, bac par bac (US-20).
 *
 * @property readAt le jour et l'heure de la ferme à la lecture.
 * @property units les unités de mesure de l'éleveur, celles qu'il n'emploie plus comprises : un repas passé peut en citer une.
 */
public data class FarmDay(
    val farm: Farm,
    val readAt: LocalDateTime,
    val tanks: List<TankDay>,
    val units: List<FeedingUnit>,
    private val weights: UnitWeights,
) {
    /** Les grammes de [quantity] à l'heure de [meal] ; inconnus tant que l'unité n'a pas de poids (CA-29.3). */
    public fun grams(
        meal: DayMeal,
        quantity: FeedQuantity,
    ): Reading<Long> = weights.grams(quantity, LocalDateTime(readAt.date, meal.planned.time))

    /** Les bacs qui ont un lot en cours, d'espèce connue ou non. */
    public val stockedTanks: Set<TankId> = tanks.filter { it !is TankDay.Empty }.map { it.tank.id }.toSet()

    /** L'unité que le bouton propose : la boîte de l'accueil si elle sert, sinon la première en service. */
    public val measure: FeedingUnit? = units.filter { it.inUse }.let { used -> used.find { it.measuringBox } ?: used.firstOrNull() }

    /**
     * La quantité portée par le bouton « Nourri » (CA-20b.3) ; `null` si l'app n'en connaît aucune. « À satiété », elle se
     * mesure dans l'unité de l'éleveur dès que son poids est connu ; ailleurs, elle reste en grammes. Une habitude prise dans une
     * unité retirée du service passe dans celle qui sert, ou en grammes ; sans son poids, rien n'est proposé.
     */
    public fun offer(
        tank: TankDay.Stocked,
        meal: DayMeal,
    ): FeedQuantity? {
        val planned = meal.planned.quantity.valueOrNull
        if (tank.plan.feeding.mode != FeedingMode.Satiety || planned == null || planned.isZero) return planned
        val serves = planned is FeedQuantity.Units && units.any { it.inUse && it.id.value == planned.unitId }
        return if (serves) planned else grams(meal, planned).valueOrNull?.let { inMeasure(meal, it) ?: FeedQuantity.Grams(it) }
    }

    /** [grams] dans l'unité de l'éleveur, à la demi-unité la plus proche et jamais nul ; `null` sans unité ou sans son poids. */
    public fun inMeasure(
        meal: DayMeal,
        grams: Long,
    ): FeedQuantity.Units? {
        // Cent demi-unités pesées d'un coup : une demi-unité seule perdrait son demi-gramme.
        val hundred = measure?.let { FeedQuantity.Units(HUNDRED, it.id.value) } ?: return null
        return grams(meal, hundred).valueOrNull?.let { weight ->
            hundred.copy(halfUnits = (grams * HUNDRED.toDouble() / weight).roundToLong().coerceAtLeast(1))
        }
    }

    /**
     * [quantity] un pas plus haut ou plus bas (CA-20b.3), jamais sous zéro : le pas du pack dans une unité, cent grammes sans
     * unité. Une quantité inconnue part de zéro.
     */
    public fun stepped(
        tank: TankDay.Stocked,
        quantity: FeedQuantity?,
        up: Boolean,
    ): FeedQuantity {
        val from = quantity ?: measure?.let { FeedQuantity.Units(0, it.id.value) } ?: FeedQuantity.Grams(0)
        val sign = if (up) 1 else -1
        return when (from) {
            is FeedQuantity.Grams -> {
                from.copy(grams = (from.grams + sign * HUNDRED).coerceAtLeast(0))
            }

            is FeedQuantity.Units -> {
                val step = tank.species.parameters.meals.adjustStepHalves
                from.copy(halfUnits = (from.halfUnits + sign * step).coerceAtLeast(0))
            }
        }
    }

    private companion object {
        const val HUNDRED = 100L
    }
}
