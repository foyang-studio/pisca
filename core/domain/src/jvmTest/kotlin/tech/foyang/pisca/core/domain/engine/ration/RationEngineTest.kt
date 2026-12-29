package tech.foyang.pisca.core.domain.engine.ration

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Cas limites du moteur de ration : bac vide, poids hors table, température hors bornes. */
class RationEngineTest {
    private val species = RealSpeciesPack.parameters
    private val engine = RationEngine(species.ration, species.packVersion)

    @Test
    fun `un bac vide reçoit une ration nulle, avec le granulé et les repas de son poids`() {
        val ration = engine.recommend(0, 600.0, 28.0, FeedingPace.Normal)
        assertEquals(0.0, ration.dailyG)
        assertEquals(0.0, ration.perMealG)
        assertEquals(2, ration.meals)
        assertEquals("6", ration.pelletMm)
        assertEquals("2.6.0", ration.packVersion)
    }

    @Test
    fun `au-delà de 2 kg, le plafond de la table et l'avertissement « hors table »`() {
        val rate = engine.rate(2_500.0, 28.0, RationTable.Blended)
        assertEquals(engine.rate(2_000.0, 28.0, RationTable.Blended).pctOfBiomass, rate.pctOfBiomass)
        assertEquals(setOf(RationWarning.WeightAboveTable), rate.warnings)
        assertEquals(
            setOf(RationWarning.WeightAboveTable, RationWarning.TemperatureAboveTable),
            engine.rate(2_500.0, 40.0, RationTable.Blended).warnings,
        )
    }

    @Test
    fun `sous la plus petite classe, la valeur du bord et l'avertissement « hors table »`() {
        val rate = engine.rate(0.5, 28.0, RationTable.Blended)
        assertEquals(engine.rate(5.5, 28.0, RationTable.Blended).pctOfBiomass, rate.pctOfBiomass)
        assertEquals(setOf(RationWarning.WeightBelowTable), rate.warnings)
        assertEquals(emptySet(), engine.rate(1.0, 28.0, RationTable.Blended).warnings)
    }

    @Test
    fun `la borne de 16 °C est déjà « alimentation très réduite », celle de 32 °C pas encore une alerte`() {
        assertEquals(setOf(RationWarning.VeryReducedFeeding), engine.rate(200.0, 16.0, RationTable.Blended).warnings)
        assertEquals(emptySet(), engine.rate(200.0, 32.0, RationTable.Blended).warnings)
        assertEquals(engine.rate(200.0, 32.0, RationTable.Blended).pctOfBiomass, engine.rate(200.0, 45.0, RationTable.Blended).pctOfBiomass)
    }

    @Test
    fun `sous la table sans atteindre le seuil « très réduite », la valeur du bord et l'avertissement « hors table »`() {
        // Pack modifié : seuil à 14 °C, table à partir de 16 °C. À 15 °C, la ligne 16 °C sert, signalée.
        val lowered = species.ration.copy(temperature = species.ration.temperature.copy(veryReducedAtOrBelowC = 14.0))
        val modified = RationEngine(lowered, species.packVersion)
        assertEquals(setOf(RationWarning.TemperatureBelowTable), modified.rate(200.0, 15.0).warnings)
        assertEquals(modified.rate(200.0, 16.0).pctOfBiomass, modified.rate(200.0, 15.0).pctOfBiomass)
        assertEquals(setOf(RationWarning.VeryReducedFeeding), modified.rate(200.0, 14.0).warnings)
        assertEquals(emptySet(), modified.rate(200.0, 16.0).warnings)
    }

    @Test
    fun `granulé de la classe fromG inclus, toG exclu, et les classes du bord au-delà`() {
        fun pellet(weightG: Double) = engine.recommend(1, weightG, 28.0, FeedingPace.Normal).pelletMm
        assertEquals("0.9-1.3", pellet(0.5))
        assertEquals("1.3-1.8", pellet(2.0))
        assertEquals("3", pellet(30.0))
        assertEquals("6", pellet(1_500.0))
        assertEquals("6", pellet(1_800.0))
    }

    @Test
    fun `repas par jour selon le poids, la dernière marche sans borne`() {
        fun meals(weightG: Double) = engine.recommend(10, weightG, 28.0, FeedingPace.Normal).meals
        assertEquals(listOf(6, 4, 4, 2, 2, 1), listOf(5.0, 10.0, 99.0, 100.0, 799.0, 800.0).map(::meals))
    }

    @Test
    fun `le mode économie applique kEconomy à la ration du mode normal`() {
        val normal = engine.recommend(100, 300.0, 26.0, FeedingPace.Normal)
        val economy = engine.recommend(100, 300.0, 26.0, FeedingPace.Economy)
        assertEquals(normal.dailyG * species.ration.appetiteEconomy.value, economy.dailyG, 1e-9)
    }

    @Test
    fun `un poids nul ou un effectif négatif est refusé`() {
        assertFailsWith<IllegalArgumentException> { engine.rate(0.0, 28.0, RationTable.Blended) }
        assertFailsWith<IllegalArgumentException> { engine.recommend(-1, 100.0, 28.0, FeedingPace.Normal) }
    }

    @Test
    fun `propriété - la ration est positive et décroît avec le poids à température fixe, de 1 g à 2 kg`() {
        for (t in listOf(16.0, 22.0, 27.0, 28.0, 32.0)) {
            var previous = Double.MAX_VALUE
            var w = 1.0
            while (w <= 2_000.0) {
                val pct = engine.rate(w, t, RationTable.Blended).pctOfBiomass
                assertTrue(pct > 0 && pct <= previous + 1e-12, "W = $w g, T = $t °C : $pct après $previous")
                previous = pct
                w += 0.5
            }
        }
    }
}
