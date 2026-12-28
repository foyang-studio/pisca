package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.stock.StockEvent
import tech.foyang.pisca.core.domain.engine.twin.Weighing
import tech.foyang.pisca.core.model.PiscaId

/** Ce que l'effectif lit du journal, dans son ordre. Un événement annulé ne compte pas. */
public fun List<HusbandryEvent>.stockEvents(): List<StockEvent> =
    filterNot { it.reversed }.mapNotNull { event ->
        when (val entry = event.entry) {
            is HusbandryEntry.Deaths -> {
                StockEvent.Deaths(event.date, entry.count)
            }

            // Vendus en kg, sans nombre : on ne sait plus combien il en reste, et on ne l'invente pas.
            is HusbandryEntry.Sale -> {
                entry.count?.let { StockEvent.Sale(event.date, it, entry.countEstimated) } ?: StockEvent.DeclaredUnknown(event.date)
            }

            is HusbandryEntry.Count -> {
                if (entry.partial) StockEvent.PartialCount(event.date, entry.count) else StockEvent.Count(event.date, entry.count)
            }

            is HusbandryEntry.StockDeclared -> {
                entry.range?.let { StockEvent.Declared(event.date, it.first, it.last) } ?: StockEvent.DeclaredUnknown(event.date)
            }

            is HusbandryEntry.Meal, is HusbandryEntry.Appetite, is HusbandryEntry.Weighing, is HusbandryEntry.OpeningCosts,
            is HusbandryEntry.Closure,
            -> {
                null
            }
        }
    }

/** Les repas donnés, chacun avec le dernier appétit noté. Le plan de repas les lit comme historique. */
public fun List<HusbandryEvent>.fedMeals(): List<FedMeal> {
    val appetites = appetites()
    return filterNot { it.reversed }.mapNotNull { event ->
        (event.entry as? HusbandryEntry.Meal)?.meal?.copy(appetite = appetites[event.id])
    }
}

/** Le dernier appétit noté de chaque repas, par identifiant du repas. */
internal fun List<HusbandryEvent>.appetites(): Map<PiscaId, Appetite> =
    filterNot { it.reversed }.mapNotNull { it.entry as? HusbandryEntry.Appetite }.associate { it.mealId to it.appetite }

/** Les pesées d'un lot empoissonné le [stockedOn], au jour du cycle. */
public fun List<HusbandryEvent>.weighings(stockedOn: LocalDate): List<Weighing> =
    filterNot { it.reversed }.mapNotNull { event ->
        val day = stockedOn.daysUntil(event.date)
        when (val sample = (event.entry as? HusbandryEntry.Weighing)?.sample) {
            null -> null
            is WeighingSample.Together -> Weighing(day, sample.totalG.toDouble() / sample.count)
            is WeighingSample.OneByOne -> Weighing.ofSample(day, sample.gramsEach.map { it.toDouble() })
            is WeighingSample.Estimated -> Weighing(day, sample.meanG.toDouble())
        }
    }
