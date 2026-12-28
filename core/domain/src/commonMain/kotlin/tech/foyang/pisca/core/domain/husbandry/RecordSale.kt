package tech.foyang.pisca.core.domain.husbandry

import kotlin.math.roundToLong

/**
 * Une vente du jour pesée. Le nombre de poissons est facultatif : l'écran le préremplit avec [proposedCount]. Laissé tel
 * quel, il s'enregistre comme estimé et l'effectif reste affiché comme estimé ([HusbandryEntry.Sale.countEstimated]) ;
 * donné par l'éleveur, il fait foi. L'argent de la vente arrive en M3.
 */
public class RecordSale(
    private val journal: HusbandryJournal,
) {
    /** Les poissons de [weightG] au poids moyen du jour, au moins un : une vente en a sorti. */
    public fun proposedCount(
        day: DayPlan,
        weightG: Long,
    ): Long {
        require(weightG > 0) { "poids vendu positif attendu : $weightG" }
        return (weightG / day.weight.centralG).roundToLong().coerceAtLeast(1)
    }

    /** @param count le nombre donné par l'éleveur ; `null` s'il n'a pas touché à l'estimation, ou s'il l'a effacée. */
    public suspend operator fun invoke(
        day: DayPlan,
        weightG: Long,
        count: Long? = null,
    ): HusbandryEvent {
        val sale = HusbandryEntry.Sale(count ?: proposedCount(day, weightG), weightG, countEstimated = count == null)
        return journal.record(day.batch.farmId, day.batch.id, sale)
    }
}
