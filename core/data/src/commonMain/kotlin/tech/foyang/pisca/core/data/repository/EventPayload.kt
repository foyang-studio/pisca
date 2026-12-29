package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.WeighingSample

/** Les valeurs propres à un événement dans sa ligne d'outbox. Une valeur absente y est `null`, jamais zéro. */
internal fun JsonObjectBuilder.put(entry: HusbandryEntry) {
    when (entry) {
        is HusbandryEntry.Meal -> {
            putMeal(entry)
        }

        is HusbandryEntry.Appetite -> {
            put("mealId", entry.mealId.value)
            put("appetite", entry.appetite.code)
        }

        is HusbandryEntry.Deaths -> {
            put("count", entry.count)
            put("causeId", entry.causeId)
        }

        is HusbandryEntry.Sale -> {
            put("count", entry.count)
            put("countEstimated", entry.countEstimated)
            put("weightG", entry.weightG)
            put("totalMinor", entry.total?.minor)
            put("currency", entry.total?.currency?.code)
        }

        is HusbandryEntry.Weighing -> {
            putSample(entry.sample)
        }

        is HusbandryEntry.Count -> {
            put("count", entry.count)
            put("partial", entry.partial)
        }

        is HusbandryEntry.StockDeclared -> {
            put("low", entry.range?.first)
            put("high", entry.range?.last)
        }

        is HusbandryEntry.OpeningCosts -> {
            put("feedBags", entry.feedBags)
            put("bagPriceMinor", entry.bagPrice.minor)
            put("otherMinor", entry.otherSpending.minor)
            put("currency", entry.bagPrice.currency.code)
        }

        is HusbandryEntry.Closure -> {
            put("remainder", entry.remainder?.code)
        }
    }
}

private fun JsonObjectBuilder.putMeal(entry: HusbandryEntry.Meal) {
    val meal = entry.meal
    val units = meal.quantity as? FeedQuantity.Units
    put("plannedDate", meal.date.toString())
    put("plannedTime", meal.time.toString())
    put("rank", meal.slot.rank)
    put("mealsOfDay", meal.slot.of)
    put("grams", (meal.quantity as? FeedQuantity.Grams)?.grams)
    put("halfUnits", units?.halfUnits)
    put("unitId", units?.unitId)
    put("mode", meal.mode.packId)
    put("pace", meal.pace.code)
    put("feedId", entry.feedId)
    put("referenceG", entry.reference?.grams)
    put("packVersion", entry.reference?.packVersion)
}

private fun JsonObjectBuilder.putSample(sample: WeighingSample) {
    when (sample) {
        is WeighingSample.Together -> {
            put("count", sample.count)
            put("totalG", sample.totalG)
        }

        is WeighingSample.OneByOne -> {
            put("gramsEach", buildJsonArray { sample.gramsEach.forEach { add(JsonPrimitive(it)) } })
        }

        is WeighingSample.Estimated -> {
            put("estimatedMeanG", sample.meanG)
        }
    }
}
