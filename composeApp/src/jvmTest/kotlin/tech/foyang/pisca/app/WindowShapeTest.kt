package tech.foyang.pisca.app

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.ui.screen.WindowFold
import kotlin.test.Test
import kotlin.test.assertEquals

/** De quel côté va la barre, des deux côtés de chaque seuil (ADR-017). */
class WindowShapeTest {
    private fun shape(
        width: Int,
        height: Int,
        fold: WindowFold? = null,
    ) = WindowShape(DpSize(width.dp, height.dp), fold)

    @Test
    fun `la barre va a gauche des 600 dp de large, ou sous 480 dp de haut sans etre etroite`() {
        val sides =
            mapOf(
                (599 to 900) to false,
                (600 to 900) to true,
                (599 to 480) to false,
                (599 to 479) to true,
                (480 to 479) to true,
                (479 to 479) to false,
                (360 to 400) to false,
                (360 to 780) to false,
                (780 to 360) to true,
                (1280 to 800) to true,
            )
        for ((size, side) in sides) assertEquals(side, shape(size.first, size.second).barAtSide, "$size")
    }

    @Test
    fun `deux volets des 640 dp, ou sur une pliure verticale`() {
        assertEquals(false, shape(639, 900).twoPanes)
        assertEquals(true, shape(640, 900).twoPanes)
        val hinge = IntRect(290, 0, 310, 900)
        assertEquals(true, shape(600, 900, WindowFold(hinge, vertical = true)).twoPanes)
        assertEquals(false, shape(600, 900, WindowFold(hinge, vertical = false)).twoPanes)
    }
}
