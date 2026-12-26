package tech.foyang.pisca.core.domain.engine.growth

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.math.exp
import kotlin.math.ln
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** G3 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. */
class GrowthGoldenTest {
    private val growth = RealSpeciesPack.parameters.growth
    private val field = GrowthModel(growth.curve("field"))
    private val optimal = GrowthModel(growth.curve("optimal"))

    @Test
    fun `G3_1 - courbe terrain, jours 0 à 168, les 13 points exacts de la source`() {
        val source = listOf(6, 22, 55, 90, 184, 230, 311, 425, 513, 605, 672, 744, 895).map(Int::toDouble)
        assertEquals(source, (0..168 step 14).map { field.weightAt(it.toDouble())!! })
    }

    @Test
    fun `G3_2 - courbe terrain, jour 7, 11,49 g`() {
        val weight = field.weightAt(7.0)!!
        assertEquals(6 * exp(ln(22.0 / 6) / 2), weight, 1e-9)
        assertEquals(11.49, Math.round(weight * 100) / 100.0)
    }

    @Test
    fun `G3_3 - poids visé 500 g sur la courbe terrain, jour 110,1`() {
        val day = field.dayFor(500.0)!!
        assertTrue(day > 98 && day < 112)
        assertEquals(110.1, Math.round(day * 10) / 10.0)
    }

    @Test
    fun `G3_4 - courbe optimale, poids visé 500 g, environ 76 jours`() = assertEquals(76, Math.round(optimal.dayFor(500.0)!!).toInt())

    @Test
    fun `G3_5 - pesée à 700 g au jour 126, la suite part de 700 g et la date du poids cible avance`() {
        assertEquals(605.0, field.weightAt(126.0))
        val recalibrated = field.recalibrate(126.0, 700.0)!!
        assertEquals(700.0, recalibrated.weightAt(126.0)!!, 1e-9)
        assertTrue(recalibrated.shiftDays > 0)
        assertTrue(recalibrated.dayFor(800.0)!! < field.dayFor(800.0)!!)
    }
}
