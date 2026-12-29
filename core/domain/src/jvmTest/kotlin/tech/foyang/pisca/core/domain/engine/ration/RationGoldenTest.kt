package tech.foyang.pisca.core.domain.engine.ration

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.rounding.RationRounding
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** G1 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. */
class RationGoldenTest {
    private val species = RealSpeciesPack.parameters
    private val engine = RationEngine(species.ration, species.packVersion)

    private fun pct(
        weightG: Double,
        temperatureC: Double,
    ) = engine.rate(weightG, temperatureC, RationTable.Blended).pctOfBiomass

    @Test
    fun `G1_1 - aux points d'appui, la valeur exacte de la table FAO (54 cas)`() {
        val fao = species.ration.faoTable
        var cases = 0
        fao.temperaturesC.forEachIndexed { row, t ->
            fao.weightAnchorsG.forEachIndexed { column, w ->
                assertEquals(fao.pct[row][column], pct(w, t), EXACT, "W = $w g, T = $t °C")
                cases++
            }
        }
        assertEquals(54, cases)
        assertEquals(listOf(5.5, 17.5, 37.5, 75.0, 200.0, 550.0), fao.weightAnchorsG)
        assertEquals((16..32 step 2).map(Int::toDouble), fao.temperaturesC)
    }

    @Test
    fun `G1_2 - 200 g à 28 °C donne 3,5 pour cent`() = assertEquals(3.5, pct(200.0, 28.0), EXACT)

    @Test
    fun `G1_3 - 375 g à 28 °C, interpolation linéaire en poids, donne 3,3 pour cent`() = assertEquals(3.3, pct(375.0, 28.0), EXACT)

    @Test
    fun `G1_4 - 200 g à 27 °C, interpolation en température, donne 3,35 pour cent`() = assertEquals(3.35, pct(200.0, 27.0), EXACT)

    @Test
    fun `G1_5 - 600 g à 28 °C, raccord de l'ADR-012, donne 1231 sur 420 pour cent`() = assertEquals(1231.0 / 420, pct(600.0, 28.0), EXACT)

    @Test
    fun `G1_6 - 900 g à 28 °C, fin du raccord, donne 1,5 pour cent`() = assertEquals(1.5, pct(900.0, 28.0), EXACT)

    @Test
    fun `G1_6b - 900 g à 26 °C, table de terrain ajustée à la température, donne 42 sur 31 pour cent`() =
        assertEquals(42.0 / 31, pct(900.0, 26.0), EXACT)

    @Test
    fun `G1_7 - à 34 °C, la ligne de 32 °C, plus l'alerte température`() {
        val rate = engine.rate(200.0, 34.0, RationTable.Blended)
        assertEquals(pct(200.0, 32.0), rate.pctOfBiomass, EXACT)
        assertEquals(setOf(RationWarning.TemperatureAboveTable), rate.warnings)
    }

    @Test
    fun `G1_8 - à 15 °C, la ligne de 16 °C, plus « alimentation très réduite »`() {
        val rate = engine.rate(200.0, 15.0, RationTable.Blended)
        assertEquals(pct(200.0, 16.0), rate.pctOfBiomass, EXACT)
        assertEquals(setOf(RationWarning.VeryReducedFeeding), rate.warnings)
    }

    @Test
    fun `G1_9 - exemple de 05 §8, 238 poissons de 600 g à 28 °C, 2 repas`() {
        val ration = engine.recommend(238, 600.0, 28.0, FeedingPace.Normal, RationTable.Blended)
        assertEquals(142_800.0, ration.biomassG, EXACT)
        assertEquals(4_185.4, ration.dailyG, GRAM)
        assertEquals(2, ration.meals)
        assertEquals(2_092.7, ration.perMealG, GRAM)
        assertEquals("6", ration.pelletMm)
        assertEquals(4.19, roundTo(ration.dailyG / 1_000, 2))
        assertEquals(2.1, roundTo(ration.perMealG / 1_000, 1))
    }

    @Test
    fun `G1_10 - même cas en mode économie, 3,14 kg par jour`() {
        val ration = engine.recommend(238, 600.0, 28.0, FeedingPace.Economy, RationTable.Blended)
        assertEquals(3_139.05, ration.dailyG, GRAM)
        assertEquals(3.14, roundTo(ration.dailyG / 1_000, 2))
    }

    @Test
    fun `G1_11 - boîte de 180 g, repas de G1_9, « 11,5 boîtes »`() {
        val perMeal = engine.recommend(238, 600.0, 28.0, FeedingPace.Normal, RationTable.Blended).perMealG
        assertEquals(11.63, roundTo(perMeal / 180, 2))
        assertEquals(23, RationRounding.halfBoxes(perMeal, 180.0))
    }

    @Test
    fun `G1_12 - de 300 à 1 500 g, à 26 et 28 °C, un écart de 7 g change la ration d'au plus 3 pour cent`() {
        var worst = 0.0
        for (t in listOf(26.0, 28.0)) {
            var w = 300.0
            while (w <= 1_500.0) {
                worst = maxOf(worst, abs(pct(w + 7, t) - pct(w, t)) / pct(w, t))
                w += 0.25
            }
        }
        assertTrue(worst <= 0.03, "écart maximal : $worst")
        assertEquals(0.0263, roundTo(worst, 4))
    }

    private fun roundTo(
        value: Double,
        decimals: Int,
    ): Double = Math.round(value * Math.pow(10.0, decimals.toDouble())) / Math.pow(10.0, decimals.toDouble())

    private companion object {
        const val EXACT = 1e-9
        const val GRAM = 1e-6
    }
}
