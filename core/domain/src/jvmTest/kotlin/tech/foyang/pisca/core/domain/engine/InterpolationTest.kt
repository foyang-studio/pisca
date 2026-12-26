package tech.foyang.pisca.core.domain.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InterpolationTest {
    private val xs = listOf(0.0, 10.0, 20.0)
    private val ys = listOf(5.0, 15.0, 10.0)

    @Test
    fun `linéaire entre deux abscisses, la valeur du bord au-delà`() {
        assertEquals(
            listOf(5.0, 5.0, 10.0, 15.0, 12.5, 10.0, 10.0),
            listOf(-5.0, 0.0, 5.0, 10.0, 15.0, 20.0, 99.0).map { interpolate(xs, ys, it) },
        )
    }

    @Test
    fun `des tables de tailles différentes ou vides sont refusées`() {
        assertFailsWith<IllegalArgumentException> { interpolate(xs, ys.drop(1), 1.0) }
        assertFailsWith<IllegalArgumentException> { interpolate(emptyList(), emptyList(), 1.0) }
    }
}
