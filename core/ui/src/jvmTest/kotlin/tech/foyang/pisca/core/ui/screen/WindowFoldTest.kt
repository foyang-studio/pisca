package tech.foyang.pisca.core.ui.screen

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals

/** Le côté libre d'une pliure : jamais un pixel dessous, toujours le plus grand. */
class WindowFoldTest {
    private val size = IntSize(1_000, 800)

    private fun vertical(
        left: Int,
        right: Int,
    ) = WindowFold(IntRect(left, 0, right, 800), vertical = true).clearSide(size)

    private fun horizontal(
        top: Int,
        bottom: Int,
    ) = WindowFold(IntRect(0, top, 1_000, bottom), vertical = false).clearSide(size)

    @Test
    fun `une pliure verticale laisse la droite, ou la gauche si elle est plus grande`() {
        assertEquals(IntRect(510, 0, 1_000, 800), vertical(490, 510))
        assertEquals(IntRect(0, 0, 690, 800), vertical(690, 710))
        assertEquals(IntRect(310, 0, 1_000, 800), vertical(290, 310))
    }

    @Test
    fun `une pliure horizontale laisse le haut, ou le bas s'il est plus grand`() {
        assertEquals(IntRect(0, 0, 1_000, 390), horizontal(390, 410))
        assertEquals(IntRect(0, 210, 1_000, 800), horizontal(190, 210))
    }

    /** Le clavier ouvert, la place s'arrête au-dessus de la pliure : tout l'écran est du bon côté. */
    @Test
    fun `une pliure hors de la place la laisse entiere`() {
        assertEquals(IntRect(0, 0, 1_000, 800), horizontal(900, 920))
        assertEquals(IntRect(0, 0, 1_000, 800), vertical(1_000, 1_020))
    }
}
