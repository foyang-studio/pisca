package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Silures
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Les silures de l'ouverture (ADR-016). Ce qui dessine passe par `runDesktopComposeUiTest`, qui installe le moteur graphique. */
@OptIn(ExperimentalTestApi::class)
class SilureTest {
    private val size = Size(360f, 780f)
    private val drop = Offset(151f, 405f)

    @Test
    fun `ils nagent jusqu'à l'impact de la goutte, puis fuient`() {
        val long = choreography(short = false)
        assertEquals(0f, long.scatter(Goutte.LAND))
        assertTrue(long.scatter(Goutte.LAND + 0.1f) > 0f)
        assertEquals(1f, long.scatter(1f))
        assertEquals(1f, long.silures(Goutte.LAND))
    }

    @Test
    fun `la version courte les prend en route et les fait fuir moins loin`() {
        val short = choreography(short = true)
        assertTrue(short.siluresStartMillis > choreography(short = false).siluresStartMillis)
        assertTrue(short.scatter(1f) > 0f)
        assertTrue(short.scatter(1f) < choreography(short = false).scatter(1f), "la version courte les fait fuir aussi loin")
    }

    @Test
    fun `ils entrent peu à peu, dans les deux versions`() {
        for (version in listOf(choreography(short = false), choreography(short = true))) {
            val presence = listOf(0f, 0.05f, 0.1f).map(version::silures)
            assertEquals(0f, presence.first())
            assertEquals(presence.sorted().distinct(), presence, "leur présence ne monte pas peu à peu")
        }
    }

    @Test
    fun `leur fuite dégage la goutte et son nom`() =
        runDesktopComposeUiTest {
            val near = Size(180f, 180f)
            assertTrue(inked(scatter = 1f, near) <= inked(scatter = 0f, near), "des silures reviennent sur la goutte")
        }

    @Test
    fun `sans présence, rien n'est dessiné`() =
        runDesktopComposeUiTest {
            assertEquals(0, inked(scatter = 0f, size, strength = 0f))
            assertTrue(inked(scatter = 0f, size) > 0)
        }

    /** ENF-5 : un silure peut passer sous un texte ; les plus petits sont hors du halo, sur l'eau profonde. */
    @Test
    fun `les textes restent lisibles par-dessus un silure`() {
        val halo = BrandColorTokens.water.copy(alpha = Goutte.GLOW_ALPHA).compositeOver(BrandColorTokens.deepWater)
        val barbel = Silures.ALPHA_NEAR * Silures.BARBEL_ALPHA
        assertContrast(SMALL_TEXT, BrandColorTokens.fishBack, Silures.ALPHA_NEAR, BrandColorTokens.deepWater)
        assertContrast(SMALL_TEXT, BrandColorTokens.fishBarbel, barbel, BrandColorTokens.deepWater)
        assertContrast(LARGE_TEXT, BrandColorTokens.fishBack, Silures.ALPHA_NEAR, halo)
        assertContrast(LARGE_TEXT, BrandColorTokens.fishBarbel, barbel, halo)
    }

    private fun assertContrast(
        minimum: Float,
        fish: Color,
        alpha: Float,
        water: Color,
    ) {
        val under = fish.copy(alpha = alpha).compositeOver(water).luminance()
        val text = BrandColorTokens.foam.luminance()
        val ratio = (max(text, under) + 0.05f) / (min(text, under) + 0.05f)
        assertTrue(ratio >= minimum, "$ratio:1, attendu $minimum:1")
    }

    private fun choreography(short: Boolean) = GoutteChoreography(spanMillis = 2_800, short = short, dotIndex = 1, letterCount = 5)

    /** Les points couverts par les silures dans un cadre [around] centré sur la goutte. */
    private fun inked(
        scatter: Float,
        around: Size,
        strength: Float = 1f,
    ): Int {
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size) {
            with(SilureDrawing(size)) { draw(Silures.STILL_MS.toFloat(), strength, scatter, drop) }
        }
        val pixels = image.toPixelMap()
        val xs = max(0f, drop.x - around.width / 2).toInt() until min(size.width, drop.x + around.width / 2).toInt()
        val ys = max(0f, drop.y - around.height / 2).toInt() until min(size.height, drop.y + around.height / 2).toInt()
        return ys.sumOf { y -> xs.count { x -> pixels[x, y].alpha > 0f } }
    }

    private companion object {
        const val SMALL_TEXT = 4.5f
        const val LARGE_TEXT = 3f
    }
}
