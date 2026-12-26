package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.model.Estimate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** CA-12.4 : courbe prévue contre pesées, écart en %, pesée incohérente du PRD §4. */
class GrowthTrackerTest {
    private val species = RealSpeciesPack.parameters
    private val tracker = GrowthTracker(species.growth.defaultCurve, species.twin, species.ration.weightCeilingG.value)

    @Test
    fun `la courbe prévue à ses points, avec la bande sans pesée`() {
        val track = tracker.track(emptyList())
        assertEquals(13, track.forecast.size)
        assertEquals(TrackPoint(0, Estimate(6, 5, 8)), track.forecast.first())
        assertEquals(TrackPoint(168, Estimate(895, 671, 1_119)), track.forecast.last())
        assertNull(track.gapPercent)
        assertEquals(emptyList(), track.weighings)
        assertEquals(2_000L, track.tableLimitG)
    }

    @Test
    fun `les pesées triées par jour, l'écart de la dernière, et un triplement en une semaine à vérifier`() {
        val track = tracker.track(listOf(Weighing(42, 99.0), Weighing(14, 20.0), Weighing(28, 55.0), Weighing(30, 165.0)))
        assertEquals(
            listOf(TrackWeighing(14, 20, false), TrackWeighing(28, 55, false), TrackWeighing(30, 165, true), TrackWeighing(42, 99, false)),
            track.weighings,
        )
        // 99 g au jour 42 contre 90 prévus : + 10 %.
        assertEquals(10, track.gapPercent)
    }

    @Test
    fun `hors de la fenêtre de sept jours, un triplement n'est pas signalé`() {
        val track = tracker.track(listOf(Weighing(14, 20.0), Weighing(22, 60.0), Weighing(21, 59.0)))
        assertEquals(listOf(false, false, false), track.weighings.map { it.toCheck })
    }

    @Test
    fun `une chute d'un facteur 3 ou plus en une semaine est à vérifier, pas au-delà ni hors de la fenêtre`() {
        val exact = tracker.track(listOf(Weighing(60, 300.0), Weighing(67, 100.0)))
        assertEquals(listOf(false, true), exact.weighings.map { it.toCheck })
        val less = tracker.track(listOf(Weighing(60, 300.0), Weighing(67, 101.0)))
        assertEquals(listOf(false, false), less.weighings.map { it.toCheck })
        val late = tracker.track(listOf(Weighing(60, 300.0), Weighing(68, 90.0)))
        assertEquals(listOf(false, false), late.weighings.map { it.toCheck })
    }

    @Test
    fun `l'écart s'arrondit, le demi s'éloignant de zéro, et vaut null hors de la courbe`() {
        assertEquals(-9, tracker.gapPercent(Weighing(14, 20.0)))
        assertEquals(50, tracker.gapPercent(Weighing(14, 33.0)))
        assertEquals(-50, tracker.gapPercent(Weighing(14, 11.0)))
        assertEquals(0, tracker.gapPercent(Weighing(14, 22.0)))
        assertNull(tracker.gapPercent(Weighing(200, 900.0)))
    }
}
