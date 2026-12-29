package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Le dessin ne ment pas (ADR-016) : proportions saisies, bord identique, rien d'inventé. */
class TankGeometryTest {
    private val density = Density(2f)
    private val size = Size(640f, 400f)
    private val square = TankOutline.Rectangular(150, 70, 100)

    @Test
    fun `la face de l'eau garde les proportions saisies`() {
        for ((outline, ratio) in listOf(square to 1.5f, TankOutline.Round(80, 100) to 0.8f, TankOutline.Round(400, 200) to 2f)) {
            val water = of(outline).water
            assertEquals(ratio, water.width / water.height, 0.01f, "$outline")
        }
    }

    @Test
    fun `un bac plus petit se dessine plus petit`() {
        assertTrue(of(TankOutline.Round(60, 50)).water.height < of(TankOutline.Round(60, 100)).water.height)
        assertTrue(of(TankOutline.Round(60, 100)).water.width < of(TankOutline.Round(120, 100)).water.width)
    }

    @Test
    fun `le bord au-dessus de l'eau est le même pour tous`() {
        val rims = extremes.map { of(it).rim }.distinct()
        assertEquals(listOf(with(density) { TankTwin.rim.toPx() }), rims)
    }

    @Test
    fun `une dimension manquante laisse la forme inconnue`() {
        val incomplete =
            listOf(
                TankOutline.Round(0, 100),
                TankOutline.Round(80, 0),
                TankOutline.Rectangular(0, 70, 100),
                TankOutline.Rectangular(150, 0, 100),
                TankOutline.Rectangular(150, 70, 0),
            )
        for (missing in incomplete) {
            assertEquals(TankOutline.Unknown, missing.known, "$missing")
            assertEquals(of(TankOutline.Unknown).water, of(missing).water, "$missing")
        }
    }

    @Test
    fun `le bac tient toujours dans son dessin`() {
        for (canvas in listOf(size, Size(300f, 188f), Size(120f, 75f))) {
            for (outline in extremes) {
                val geometry = TankGeometry.of(outline, canvas, density)
                val top = geometry.water.top - geometry.lip - geometry.rim
                val round = if (outline is TankOutline.Round) geometry.lip else 0f
                val whole = Rect(geometry.water.left, top, geometry.water.right, geometry.water.bottom + round)
                assertTrue(
                    whole.left >= 0 && whole.top >= 0 && whole.right <= canvas.width && whole.bottom <= canvas.height,
                    "$outline : $whole",
                )
            }
        }
    }

    private fun of(outline: TankOutline) = TankGeometry.of(outline, size, density)

    private companion object {
        val extremes =
            listOf(
                TankOutline.Unknown,
                TankOutline.Rectangular(150, 70, 100),
                TankOutline.Rectangular(10_000, 5_000, 30),
                TankOutline.Rectangular(20, 20, 500),
                TankOutline.Round(2_000, 40),
                TankOutline.Round(10, 1),
                TankOutline.Round(30, 400),
            )
    }
}
