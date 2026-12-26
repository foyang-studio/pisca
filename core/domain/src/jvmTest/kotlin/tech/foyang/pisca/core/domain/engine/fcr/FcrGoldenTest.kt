package tech.foyang.pisca.core.domain.engine.fcr

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals

/** G2 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. */
class FcrGoldenTest {
    private val calculator = FcrCalculator(RealSpeciesPack.parameters.fcr)

    @Test
    fun `G2_1 - Oladele, 500 juvéniles à 6 g, 551,07 kg d'aliment, 498,75 kg produits, IC 1,1116`() {
        val fcr = calculator.fcr(FcrPeriod(feedG = 551_070, startBiomassG = 3_000, endBiomassG = 498_750))!!
        assertEquals(551.07 / 495.75, fcr, 1e-12)
        assertEquals(1.1116, Math.round(fcr * 10_000) / 10_000.0)
    }

    @Test
    fun `G2_2 - IC de 1,2, 1,4 et 1,7, classes bon, moyen, mauvais`() {
        // Un gain de 100 kg et 120, 140, 170 kg d'aliment : IC 1,2, 1,4 et 1,7 exactement.
        val classes =
            listOf(120_000L, 140_000L, 170_000L).map {
                calculator.classify(FcrPeriod(feedG = it, startBiomassG = 0, endBiomassG = 100_000))
            }
        assertEquals(listOf(FcrClass.Good, FcrClass.Average, FcrClass.Bad), classes)
    }

    @Test
    fun `G2_3 - le dénominateur inclut la biomasse des morts retirés et des ventes`() {
        val period = FcrPeriod(feedG = 500_000, startBiomassG = 3_000, endBiomassG = 400_000, deadBiomassG = 10_000, soldBiomassG = 50_000)
        assertEquals(500.0 / 457.0, calculator.fcr(period)!!, 1e-12)
    }
}
