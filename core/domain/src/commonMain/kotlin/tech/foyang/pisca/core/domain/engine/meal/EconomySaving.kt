package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.DateTimeUnit
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.Ration
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.species.SpeciesParameters
import kotlin.math.roundToLong

/**
 * Ce que le mode économie épargne par semaine (CA-23.1), au poids et à l'appétit d'aujourd'hui : la ration de [Ration]
 * au `k` normal moins celle au `k` d'économie, sur sept jours, puis au prix du kilo d'aliment.
 */
public class EconomySaving(
    species: SpeciesParameters,
) {
    private val appetite = AppetiteEngine(species.ration, species.appetite)

    public fun perWeek(
        reference: Ration,
        history: List<FedMeal>,
        feedPricePerKg: Money,
    ): FeedSaving {
        val saved = appetite.coefficient(history, FeedingPace.Normal) - appetite.coefficient(history, FeedingPace.Economy)
        val grams = (reference.biomassG * reference.pctOfBiomass / 100 * saved * DateTimeUnit.WEEK.days).roundToLong()
        return FeedSaving(grams, feedValue(grams, feedPricePerKg))
    }
}
