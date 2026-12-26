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
    ) {
        assertEquals(central, estimate.centralG, 1e-9)
        assertEquals(low, estimate.lowG, 1e-9)
        assertEquals(high, estimate.highG, 1e-9)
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
        assertEquals(setOf(WeightSignal.BeyondCurve), estimate.signals)
    }

    @Test
    fun `recalée, au bout de la courbe, son dernier poids, signalé`() {
        val weighing = Weighing(154, 744.0)
        assertEquals(895.0, estimator.estimate(168, weighing).centralG, 1e-9)
        val beyond = estimator.estimate(170, weighing)
        assertEquals(895.0, beyond.centralG, 1e-9)
        assertEquals(setOf(WeightSignal.BeyondCurve), beyond.signals)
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
