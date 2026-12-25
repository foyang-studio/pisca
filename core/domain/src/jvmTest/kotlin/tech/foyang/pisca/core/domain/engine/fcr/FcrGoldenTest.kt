package tech.foyang.pisca.core.domain.engine.fcr

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals

/** G2 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. */
class FcrGoldenTest {
    private val calculator = FcrCalculator(RealSpeciesPack.parameters.fcr)

    @Test
    fun `G2_1 - Oladele, 500 juvéniles à 6 g, 551,07 kg d'aliment, 498,75 kg produits, IC 1,1116`() {
        val fcr = calculator.fcr(FcrPeriod(feedKg = 551.07, startBiomassKg = 3.0, endBiomassKg = 498.75))!!
        assertEquals(551.07 / 495.75, fcr, 1e-12)
        assertEquals(1.1116, Math.round(fcr * 10_000) / 10_000.0)
    }

    @Test
    fun `G2_2 - IC de 1,2, 1,4 et 1,7, classes bon, moyen, mauvais`() {
        assertEquals(listOf(FcrClass.Good, FcrClass.Average, FcrClass.Bad), listOf(1.2, 1.4, 1.7).map(calculator::classify))
    }

    @Test
    fun `G2_3 - le dénominateur inclut la biomasse des morts retirés et des ventes`() {
        val period = FcrPeriod(feedKg = 500.0, startBiomassKg = 3.0, endBiomassKg = 400.0, deadBiomassKg = 10.0, soldBiomassKg = 50.0)
        assertEquals(500.0 / 457.0, calculator.fcr(period)!!, 1e-12)
    }
}
