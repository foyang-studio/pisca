package tech.foyang.pisca.core.domain.engine.ration

import tech.foyang.pisca.core.domain.engine.interpolate
import tech.foyang.pisca.core.domain.engine.midpoint
import tech.foyang.pisca.core.model.species.RationParameters

/**
 * Le moteur de ration (G1). Toutes les valeurs viennent du SpeciesPack ; le moteur n'en porte aucune (R10).
 *
 * [RationTable.Field], la proposition : la table de terrain à tous les poids, `α = 1` dans la formule qui suit.
 * [RationTable.Blended] : table FAO en interpolation bilinéaire (poids, température), raccordée à la table de terrain de 550 à
 * 900 g (ADR-012, option 1) :
 * `pct = (1 − α)·FAO(W, T) + α·Terrain(W)·FAO(fromG, T) / FAO(fromG, fieldReferenceC)`,
 * avec `α = clamp((W − fromG) / (toG − fromG), 0, 1)` et `Terrain` interpolé entre les milieux de classe.
 */
public class RationEngine(
    private val parameters: RationParameters,
    private val packVersion: String,
) {
    private val fao = parameters.faoTable
    private val fieldMidWeights = parameters.fieldTable.map { midpoint(it.fromG, it.toG) }
    private val fieldMidPct = parameters.fieldTable.map { midpoint(it.pctMin, it.pctMax) }

    /** Le pourcentage de la biomasse par jour, pour un poids moyen [weightG] et une eau à [temperatureC]. */
    public fun rate(
        weightG: Double,
        temperatureC: Double,
        table: RationTable = RationTable.Proposed,
    ): RationRate {
        // Un lot sans poids connu n'a pas de ration : l'appelant ne la demande pas (revue de la #27).
        require(weightG > 0) { "poids moyen positif attendu : $weightG" }
        val warnings = waterWarnings(temperatureC).toMutableSet()
        val t = temperatureC.coerceAtMost(parameters.temperature.maxTableC)
        val ceiling = parameters.weightCeilingG.value
        if (weightG > ceiling) warnings += RationWarning.WeightAboveTable
        if (weightG < fao.lowestWeightG) warnings += RationWarning.WeightBelowTable
        val w = weightG.coerceAtMost(ceiling)

        val blend = parameters.blend
        val alpha =
            when (table) {
                RationTable.Blended -> ((w - blend.fromG.value) / (blend.toG.value - blend.fromG.value)).coerceIn(0.0, 1.0)
                RationTable.Field -> 1.0
            }
        val field =
            interpolate(fieldMidWeights, fieldMidPct, w) * faoPct(blend.fromG.value, t) /
                faoPct(blend.fromG.value, blend.fieldReferenceC.value)
        return RationRate((1 - alpha) * faoPct(w, t) + alpha * field, warnings)
    }

    /** Les alertes de l'eau, qui valent même sans poids connu (CA-20.4). */
    public fun waterWarnings(temperatureC: Double): Set<RationWarning> {
        val temperature = parameters.temperature
        return buildSet {
            if (temperatureC > temperature.alertAboveC) add(RationWarning.TemperatureAboveTable)
            if (temperatureC <= temperature.veryReducedAtOrBelowC) {
                add(RationWarning.VeryReducedFeeding)
            } else if (temperatureC < fao.temperaturesC.first()) {
                add(RationWarning.TemperatureBelowTable)
            }
        }
    }

    /**
     * La ration du jour d'un bac de [fishCount] poissons de [weightG] grammes en moyenne. Un bac vide reçoit une
     * ration nulle, avec le granulé et le nombre de repas de son poids.
     */
    public fun recommend(
        fishCount: Long,
        weightG: Double,
        temperatureC: Double,
        pace: FeedingPace,
        table: RationTable = RationTable.Proposed,
    ): Ration {
        require(fishCount >= 0) { "effectif négatif : $fishCount" }
        val rate = rate(weightG, temperatureC, table)
        val appetite =
            when (pace) {
                FeedingPace.Normal -> parameters.appetiteDefault.value
                FeedingPace.Economy -> parameters.appetiteEconomy.value
            }
        val biomassG = fishCount * weightG
        val dailyG = biomassG * rate.pctOfBiomass / 100 * appetite
        val meals = parameters.meals.first { rule -> rule.belowG?.let { weightG < it } ?: true }.meals
        return Ration(
            biomassG = biomassG,
            pctOfBiomass = rate.pctOfBiomass,
            dailyG = dailyG,
            meals = meals,
            perMealG = dailyG / meals,
            pelletMm = pellet(weightG),
            warnings = rate.warnings,
            packVersion = packVersion,
        )
    }

    /** Granulé de la classe `fromG ≤ W < toG` ; au-delà de la dernière classe, la dernière ; en deçà, la première. */
    private fun pellet(weightG: Double): String {
        val rows = parameters.fieldTable
        return (
            rows.firstOrNull { weightG >= it.fromG && weightG < it.toG }
                ?: if (weightG < rows.first().fromG) rows.first() else rows.last()
        ).pelletMm
    }

    private fun faoPct(
        weightG: Double,
        temperatureC: Double,
    ): Double {
        val byWeight = fao.weightAnchorsG.indices.map { column -> interpolate(fao.temperaturesC, fao.pct.map { it[column] }, temperatureC) }
        return interpolate(fao.weightAnchorsG, byWeight, weightG)
    }
}
