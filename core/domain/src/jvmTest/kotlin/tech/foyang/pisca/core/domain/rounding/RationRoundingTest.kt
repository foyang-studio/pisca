package tech.foyang.pisca.core.domain.rounding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RationRoundingTest {
    @Test
    fun `la demi-boîte la plus proche, le demi vers le haut`() {
        // 0 ; 44 g = 0,24 demi → 0 ; 45 g = un quart de boîte, le demi vers le haut → 1 ; 90 g = 1 ; 135 g → 2.
        assertEquals(
            listOf(0L, 0L, 1L, 1L, 2L, 2L),
            listOf(0.0, 44.0, 45.0, 90.0, 135.0, 180.0).map { RationRounding.halfBoxes(it, 180.0) },
        )
    }

    @Test
    fun `une boîte vide ou une ration négative est refusée`() {
        assertFailsWith<IllegalArgumentException> { RationRounding.halfBoxes(100.0, 0.0) }
        assertFailsWith<IllegalArgumentException> { RationRounding.halfBoxes(-1.0, 180.0) }
    }
}
