package tech.foyang.pisca.core.domain.engine.growth

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Cas limites du modèle de croissance : hors de la courbe, en jours comme en poids. */
class GrowthModelTest {
    private val growth = RealSpeciesPack.parameters.growth
    private val field = GrowthModel(growth.defaultCurve)

    @Test
    fun `la courbe par défaut du pack est la courbe terrain`() = assertEquals("field", growth.defaultCurveId)

    @Test
    fun `hors de la courbe, le modèle n'extrapole pas`() {
        assertNull(field.weightAt(-1.0))
        assertNull(field.weightAt(169.0))
        assertNull(field.dayFor(5.0))
        assertNull(field.dayFor(896.0))
        assertNull(field.recalibrate(126.0, 1_000.0))
    }

    @Test
    fun `un poids de la courbe rend son jour exact`() = assertEquals(98.0, field.dayFor(425.0))

    @Test
    fun `une bande en retard décale la courbe vers l'arrière`() {
        val late = field.recalibrate(126.0, 500.0)!!
        assertTrue(late.shiftDays < 0)
        assertEquals(500.0, late.weightAt(126.0)!!, 1e-9)
        assertTrue(late.dayFor(800.0)!! > field.dayFor(800.0)!!)
    }

    @Test
    fun `propriété - poids et jour sont réciproques sur toute la courbe`() {
        var day = 0.0
        while (day <= 168.0) {
            assertEquals(day, field.dayFor(field.weightAt(day)!!)!!, 1e-9)
            day += 0.5
        }
    }
}
