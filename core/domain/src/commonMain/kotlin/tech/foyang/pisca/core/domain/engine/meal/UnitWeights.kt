package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.domain.engine.Missing
import tech.foyang.pisca.core.domain.engine.Reading

/**
 * Les grammes d'une quantité saisie en unités, calculés à la lecture (ADR-006 §4, CA-29.3) : le repas enregistré n'est
 * jamais modifié. [weights] est dans l'ordre d'enregistrement.
 *
 * Le poids retenu est le dernier, par date d'effet, qui vaut à l'heure du repas ; à date égale, le dernier enregistré.
 * Un poids propre à l'aliment passe avant le poids général. Sans poids, les grammes sont inconnus, jamais zéro.
 */
public class UnitWeights(
    private val weights: List<UnitWeight>,
) {
    /** Les grammes de [quantity], donnée à [at] avec l'aliment [feedId]. Une quantité déjà en grammes les garde. */
    public fun grams(
        quantity: FeedQuantity,
        at: LocalDateTime,
        feedId: String? = null,
    ): Reading<Long> =
        when (quantity) {
            is FeedQuantity.Grams -> {
                Reading.Known(quantity.grams)
            }

            is FeedQuantity.Units -> {
                val usable = weights.filter { it.unitId == quantity.unitId && (it.appliesToPast || it.effectiveFrom <= at) }
                val weight =
                    usable.filter { feedId != null && it.feedId == feedId }.latest() ?: usable.filter { it.feedId == null }.latest()
                // Demi vers le haut, en entiers.
                weight?.let { Reading.Known((quantity.halfUnits * it.fullG + 1) / HALVES_PER_BOX) } ?: Reading.unknown(Missing.UnitWeight)
            }
        }

    private fun List<UnitWeight>.latest(): UnitWeight? = sortedBy { it.effectiveFrom }.lastOrNull()

    private companion object {
        // Deux demi-unités par unité pleine ; l'unité nommée est la « boîte » de CA-03.
        private const val HALVES_PER_BOX = 2
    }
}
