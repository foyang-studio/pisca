package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Les bords de la courbe tenue : un jour impossible, et une pesée au-dessus de la courbe. */
class HeldCurveTest {
    private val curve = RealSpeciesPack.parameters.growth.defaultCurve

    @Test
    fun `un jour négatif, ou d'avant la pesée, est refusé`() {
        assertFailsWith<IllegalArgumentException> { HeldCurve(curve).weightAt(-1) }
        assertFailsWith<IllegalArgumentException> { HeldCurve(curve, Weighing(10, 30.0)).weightAt(9) }
    }

    @Test
    fun `une pesée au-dessus de la courbe est tenue, et n'atteint que les poids qu'elle dépasse`() {
        val heavy = HeldCurve(curve, Weighing(150, 900.0))
        assertEquals(WeightReading(900.0, setOf(WeightSignal.BeyondCurve)), heavy.weightAt(150))
        assertEquals(WeightReading(900.0, setOf(WeightSignal.BeyondCurve)), heavy.weightAt(160))
        assertEquals(150.0, heavy.dayFor(900.0))
        assertNull(heavy.dayFor(901.0))
    }

    /** Un recalage refusé pour une autre raison rendrait la courbe du pack, sans un mot. */
    @Test
    fun `toute pesée de la courbe la recale, ses deux bouts compris`() {
        val points = curve.points.map { it.grams }
        val between = points.zipWithNext { a, b -> (a + b) / 2 }
        for (grams in points + between) {
            assertEquals(LATE.toDouble(), assertNotNull(HeldCurve(curve, Weighing(LATE, grams)).dayFor(grams)), 1e-9, "pesée de $grams g")
        }
    }

    @Test
    fun `une pesée sous la courbe la recale sur le jour où elle la rejoint`() {
        val first = curve.points.first()
        val held = HeldCurve(curve, Weighing(LATE, first.grams / 2))
        val joined = assertNotNull(held.dayFor(first.grams))
        assertTrue(joined > LATE, "le premier point atteint le jour $joined, avant la pesée")
        val length = curve.points.last().day - first.day
        assertEquals(joined + length, assertNotNull(held.dayFor(curve.points.last().grams)), 1e-9)
    }

    private companion object {
        /** Bien après la fin de la courbe : sans recalage, aucun jour ne tomberait juste. */
        const val LATE = 400
    }
}
