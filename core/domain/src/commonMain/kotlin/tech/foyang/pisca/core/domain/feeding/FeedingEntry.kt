package tech.foyang.pisca.core.domain.feeding

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Ce que l'éleveur règle pour nourrir un bac (US-29). Changer de méthode n'efface pas les réponses d'une autre.
 *
 * @property meals dans l'ordre des heures, sans doublon ; vide, l'app choisit les heures d'après le poids.
 * @property aside les repas laissés en passant à « Pisca choisit » : ils reviennent tels quels, et leurs quantités s'enregistrent.
 * @property unitId l'unité des quantités ; `null` pour des grammes.
 * @property percentHundredths « Mon pourcentage » en centièmes : 250 pour 2,5 %.
 * @property table `null` tant que l'éleveur laisse l'app proposer.
 */
public data class FeedingEntry(
    val mode: FeedingMode,
    val meals: List<MealEntry> = emptyList(),
    val unitId: String? = null,
    val percentHundredths: Long? = null,
    val pace: FeedingPace = FeedingPace.Normal,
    val table: RationTable? = null,
    val aside: List<MealEntry> = emptyList(),
) {
    /** Un repas passe de [from] à [to] en gardant sa quantité ; sans [from], il s'ajoute. Une heure déjà prise ne change rien. */
    public fun withTime(
        from: LocalTime?,
        to: LocalTime,
    ): FeedingEntry {
        if (meals.any { it.time == to }) return this
        val moved = meals.find { it.time == from }?.copy(time = to) ?: MealEntry(to)
        return copy(meals = (meals.filter { it.time != from } + moved).sortedBy { it.time })
    }

    public fun without(time: LocalTime): FeedingEntry = copy(meals = meals.filter { it.time != time })

    /** Ces heures-là, chacune avec sa quantité si elle en avait une. */
    public fun withTimes(times: List<LocalTime>): FeedingEntry =
        copy(meals = times.map { time -> meals.find { it.time == time } ?: MealEntry(time) })

    /** L'app choisit les heures ; celles de l'éleveur et leurs quantités attendent qu'il les reprenne. */
    public fun withAppTimes(): FeedingEntry = if (meals.isEmpty()) this else copy(meals = emptyList(), aside = meals)

    public fun withAmount(
        time: LocalTime,
        amount: Long?,
    ): FeedingEntry = copy(meals = meals.map { if (it.time == time) it.copy(amount = amount) else it })

    /** Un nombre de bols ne devient pas un nombre de grammes : changer d'unité vide les quantités. */
    public fun withUnit(unitId: String?): FeedingEntry =
        if (unitId == this.unitId) this else copy(unitId = unitId, meals = meals.map { it.copy(amount = null) })

    /** La première quantité dite, à tous les repas. */
    public fun evenly(): FeedingEntry {
        val first = meals.firstNotNullOfOrNull { it.amount } ?: return this
        return copy(meals = meals.map { it.copy(amount = first) })
    }
}
