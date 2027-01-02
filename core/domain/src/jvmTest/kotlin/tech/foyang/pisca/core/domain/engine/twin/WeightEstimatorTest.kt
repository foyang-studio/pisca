package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.model.EstimateBasis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** ADR-006 §5 : poids moyen, sur la courbe terrain du pack embarqué. */
class WeightEstimatorTest {
    private val species = RealSpeciesPack.parameters
    private val estimator = WeightEstimator(species.growth.defaultCurve, species.twin)

    private fun assertBand(
        central: Double,
        low: Double,
        high: Double,
        estimate: WeightEstimate,
        tolerance: Double = 1e-9,
    ) {
        assertEquals(central, estimate.centralG, tolerance)
        assertEquals(low, estimate.lowG, tolerance)
        assertEquals(high, estimate.highG, tolerance)
    }

    @Test
    fun `sans pesée, la courbe du pack au jour du cycle, à plus ou moins 25 pour cent (CA-10_3)`() {
        val estimate = estimator.estimate(14, null)
        assertBand(22.0, 16.5, 27.5, estimate)
        assertEquals(EstimateBasis.Curve, estimate.basis)
        assertEquals(emptySet(), estimate.signals)
    }

    @Test
    fun `sans pesée après la courbe, le dernier poids, signalé, sans extrapolation`() {
        val estimate = estimator.estimate(200, null)
        assertBand(895.0, 671.25, 1_118.75, estimate)
        assertEquals(setOf(WeightSignal.BeyondCurve), estimate.signals)
    }

    @Test
    fun `une pesée sans poids individuels vaut à plus ou moins 10 pour cent, plus 1 pour cent par jour écoulé`() {
        val weighing = Weighing(28, 55.0)
        assertBand(55.0, 49.5, 60.5, estimator.estimate(28, weighing))
        // 55 g au jour 28 : la pesée tombe sur la courbe, la suite la suit (90 g au jour 42), à ± (10 + 14) %.
        val later = estimator.estimate(42, weighing)
        assertBand(90.0, 68.4, 111.6, later)
        assertEquals(EstimateBasis.Weighing, later.basis)
    }

    @Test
    fun `la pesée recale la courbe - en avance, la suite garde son avance`() {
        // 90 g au jour 28 : quatorze jours d'avance sur la courbe, 184 g attendus au jour 42.
        assertEquals(184.0, estimator.estimate(42, Weighing(28, 90.0)).centralG, 1e-9)
    }

    @Test
    fun `avec les poids individuels, plus ou moins z fois l'écart-type sur racine de n`() {
        // 90 et 110 g : moyenne 100, écart-type 14,14, / √2 = 10, × 1,96 = 19,6 %.
        val sample = Weighing.ofSample(42, listOf(90.0, 110.0))
        assertEquals(100.0, sample.meanG)
        assertBand(100.0, 80.4, 119.6, estimator.estimate(42, sample))
        // Un seul poisson pesé : pas d'écart-type, la valeur du pack.
        assertBand(100.0, 90.0, 110.0, estimator.estimate(42, Weighing.ofSample(42, listOf(100.0))))
    }

    @Test
    fun `une pesée hors des poids de la courbe est tenue telle quelle, signalée`() {
        val estimate = estimator.estimate(160, Weighing(150, 900.0))
        assertBand(900.0, 720.0, 1_080.0, estimate)
        // Dix jours après la pesée : elle est aussi trop ancienne (sampling.reminderDays, R10).
        assertEquals(setOf(WeightSignal.BeyondCurve, WeightSignal.StaleWeighing), estimate.signals)
        assertEquals(setOf(WeightSignal.BeyondCurve), estimator.estimate(150, Weighing(150, 900.0)).signals)
    }

    @Test
    fun `recalée, au bout de la courbe, son dernier poids, signalé`() {
        val weighing = Weighing(154, 744.0)
        assertEquals(895.0, estimator.estimate(168, weighing).centralG, 1e-9)
        val beyond = estimator.estimate(170, weighing)
        assertEquals(895.0, beyond.centralG, 1e-9)
        assertEquals(setOf(WeightSignal.BeyondCurve, WeightSignal.StaleWeighing), beyond.signals)
    }

    @Test
    fun `golden - alevins de 4 g au jour 0, sous la courbe, la rejoignent au taux du premier segment`() {
        // Calcul à la main : SGR du premier segment ln(22 / 6) / 14 = 9,2806 %/j ; 4 → 6 g en ln(1,5) / 0,092806
        // = 4,369 jours ; le jour 60 est le jour 55,631 de la courbe, entre (42 ; 90) et (56 ; 184) :
        // 90 × exp(ln(184 / 90) × 13,631 / 14) = 180,56 g. Fourchette : ± (10 + 60 × 1) %.
        val fry = Weighing(0, 4.0)
        val day60 = estimator.estimate(60, fry)
        assertBand(180.5647, 54.1694, 306.9600, day60, tolerance = 1e-3)
        assertEquals(setOf(WeightSignal.StaleWeighing), day60.signals)
        // Sous 6 g, hors de la courbe : 4 × exp(0,092806 × 4) = 5,80 g au jour 4, signalé.
        val day4 = estimator.estimate(4, fry)
        assertEquals(5.7980, day4.centralG, 1e-3)
        assertEquals(setOf(WeightSignal.BelowCurveStart), day4.signals)
        assertEquals(setOf(WeightSignal.BelowCurveStart), estimator.estimate(0, fry).signals)
        // Au jour 5, la courbe est rejointe depuis 0,631 jour : 6 × exp(0,092806 × 0,631) = 6,36 g.
        assertEquals(6.3616, estimator.estimate(5, fry).centralG, 1e-3)
        assertEquals(emptySet(), estimator.estimate(5, fry).signals)
    }

    @Test
    fun `golden - le poids dit à la mise en charge recale la courbe, plus lourd ou plus léger (G4bis_10 à G4bis_12)`() {
        // Calcul à la main : 15 g sont au jour ln(15 / 6) / 0,092806 = 9,873 de la courbe ; le jour 28 en est le 37,873,
        // entre (28 ; 55) et (42 ; 90) : 55 × exp(ln(90 / 55) × 9,873 / 14) = 77,84 g.
        assertBand(77.8389, 58.3792, 97.2986, estimator.estimate(28, null, 15.0), tolerance = 1e-3)
        // 4 g rejoignent 6 g en 4,369 jours ; le jour 28 est le 23,631 de la courbe, entre (14 ; 22) et (28 ; 55).
        assertBand(41.3217, 30.9913, 51.6521, estimator.estimate(28, null, 4.0), tolerance = 1e-3)
        // Sans poids dit : la courbe du pack.
        assertBand(55.0, 41.25, 68.75, estimator.estimate(28, null))
    }

    @Test
    fun `un poids dit n'est pas une pesée - la base reste la courbe, jamais « trop ancienne », et une pesée le remplace`() {
        assertBand(15.0, 11.25, 18.75, estimator.estimate(0, null, 15.0))
        val later = estimator.estimate(60, null, 15.0)
        assertEquals(EstimateBasis.Curve to emptySet(), later.basis to later.signals)
        assertEquals(setOf(WeightSignal.BelowCurveStart), estimator.estimate(1, null, 4.0).signals)
        val weighing = Weighing(20, 30.0)
        assertEquals(estimator.estimate(28, weighing), estimator.estimate(28, weighing, 15.0))
    }

    @Test
    fun `un poids dit au-dessus de la courbe est tenu tel quel, signalé, et reste à plus ou moins 25 pour cent`() {
        val told =
            species.growth.defaultCurve.points
                .last()
                .grams + 100
        for (day in listOf(0, 1, 60)) {
            val estimate = estimator.estimate(day, null, told)
            assertEquals(told, estimate.centralG, "jour $day")
            assertEquals(EstimateBasis.Curve to setOf(WeightSignal.BeyondCurve), estimate.basis to estimate.signals, "jour $day")
            assertEquals(told * 0.75, estimate.lowG, 1e-9)
            assertEquals(told * 1.25, estimate.highG, 1e-9)
        }
    }

    @Test
    fun `une pesée de moins de 10 jours n'est pas trop ancienne, à 10 jours elle l'est, et la fourchette ne change pas`() {
        val weighing = Weighing(28, 55.0)
        assertEquals(emptySet(), estimator.estimate(37, weighing).signals)
        val stale = estimator.estimate(38, weighing)
        assertEquals(setOf(WeightSignal.StaleWeighing), stale.signals)
        assertEquals(20.0, (stale.highG / stale.centralG - 1) * 100, 1e-9)
    }

    @Test
    fun `100 jours après la pesée, la borne basse vaut zéro, jamais moins, et les grammes s'arrondissent pour l'affichage`() {
        // 10 % de dispersion + 100 jours × 1 % de dérive = 110 % : la borne basse calculée serait négative.
        val far = estimator.estimate(100, Weighing(0, 6.0))
        assertEquals(0.0, far.lowG)
        val sample = Weighing.ofSample(0, listOf(4.0, 6.0, 8.0))
        assertTrue((0..200).all { day -> estimator.estimate(day, sample).lowG >= 0.0 && estimator.estimate(day, null).lowG >= 0.0 })
        assertEquals(437L, far.grams.value)
        assertEquals(0L, far.grams.low)
    }

    @Test
    fun `un jour négatif, une pesée après le jour estimé ou des poids non positifs sont refusés`() {
        assertFailsWith<IllegalArgumentException> { estimator.estimate(-1, null) }
        assertFailsWith<IllegalArgumentException> { estimator.estimate(10, Weighing(11, 30.0)) }
        assertFailsWith<IllegalArgumentException> { Weighing(-1, 30.0) }
        assertFailsWith<IllegalArgumentException> { Weighing(1, 0.0) }
        assertFailsWith<IllegalArgumentException> { Weighing(1, 30.0, listOf(0.0)) }
        assertFailsWith<IllegalArgumentException> { Weighing.ofSample(1, emptyList()) }
        assertFailsWith<IllegalArgumentException> { WeightEstimate(10.0, 11.0, 12.0, EstimateBasis.Weighing) }
        assertFailsWith<IllegalArgumentException> { WeightEstimate(10.0, 9.0, 8.0, EstimateBasis.Weighing) }
        assertFailsWith<IllegalArgumentException> { WeightEstimate(10.0, -1.0, 12.0, EstimateBasis.Weighing) }
    }
}
