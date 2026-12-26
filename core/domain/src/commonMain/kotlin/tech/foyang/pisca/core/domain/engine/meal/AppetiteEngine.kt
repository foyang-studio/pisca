package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.model.species.AppetiteParameters
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.RationParameters

/**
 * `k_appétit` d'un bac en mode « Ration calculée » (CA-22.2, CA-23.1) :
 * `k = clamp(base × appétit observé, kMin, kMax)`, avec la base du mode normal ou économie.
 *
 * L'appétit observé part de 1 et suit les repas dans l'ordre, borné à chaque pas : un bac qui a longtemps tout
 * mangé vite redescend dès le premier reste. Deux « tout mangé vite » de suite valent un pas, puis le compte
 * repart ; un repas sans appétit noté coupe la suite.
 * - Un repas « À satiété » n'apprend rien : sa quantité ne vient pas de `k`.
 * - En économie, « tout mangé vite » est attendu, les poissons sont servis sous leur faim : il ne fait pas monter
 *   `k`, sinon l'appétit annulerait le mode choisi. Un reste fait toujours baisser.
 */
public class AppetiteEngine(
    private val ration: RationParameters,
    private val parameters: AppetiteParameters,
) {
    public fun coefficient(
        history: List<FedMeal>,
        pace: FeedingPace,
    ): Double {
        val base =
            when (pace) {
                FeedingPace.Normal -> ration.appetiteDefault.value
                FeedingPace.Economy -> ration.appetiteEconomy.value
            }
        return bounded(base * observed(history))
    }

    private fun observed(history: List<FedMeal>): Double {
        var k = 1.0
        var previousAteFast = false
        for (meal in history.sortedWith(compareBy({ it.date }, { it.time }))) {
            val ateFast = meal.appetite == Appetite.AteFast && meal.mode == FeedingMode.Calculated && meal.pace == FeedingPace.Normal
            val raised = ateFast && previousAteFast
            when {
                raised -> k = bounded(k * parameters.stepUp.value)
                meal.appetite == Appetite.Leftover && meal.mode == FeedingMode.Calculated -> k = bounded(k * parameters.stepDown.value)
            }
            previousAteFast = ateFast && !raised
        }
        return k
    }

    private fun bounded(k: Double): Double = k.coerceIn(parameters.kMin.value, parameters.kMax.value)
}
