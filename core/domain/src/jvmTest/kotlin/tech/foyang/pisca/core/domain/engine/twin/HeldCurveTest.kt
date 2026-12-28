package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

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
}
