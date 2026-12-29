package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Le repli se voit dans le dessin : la même image, au même instant, après une cadence normale ou une lenteur. */
@OptIn(ExperimentalTestApi::class)
class SlowDrawingTest {
    private val size = Size(180f, 390f)
    private val choreography = GoutteChoreography(3_000, short = false, dotIndex = 1, letterCount = 5)
    private val anchors = OpeningAnchors(slot = Offset(90f, 140f), slotDiameter = 48f, dot = Offset(75f, 200f), dotSize = 6f)

    /** L'image de l'instant [AT], après des images aux écarts [gaps]. */
    private fun imageAfter(vararg gaps: Long): IntArray {
        val drawing = GoutteDrawing(size, iconPx = 80f)
        var now = AT - gaps.sum()
        var image = draw(drawing, now)
        for (gap in gaps) {
            now += gap
            image = draw(drawing, now)
        }
        return image
    }

    private fun draw(
        drawing: GoutteDrawing,
        now: Long,
    ): IntArray {
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size) {
            with(drawing) { play(choreography, anchors, U, GoutteTime(now, PLAYED, holdMillis = null)) }
        }
        return image.toPixelMap().buffer
    }

    @Test
    fun `une lenteur retire les caustiques de l'image, puis les silures`() =
        runDesktopComposeUiTest {
            val calm = LongArray(SETTLE) { SMOOTH }
            val smooth = imageAfter(SMOOTH, *LongArray(3) { SMOOTH }, *calm)
            val noCaustics = imageAfter(SMOOTH, *LongArray(Goutte.CAUSTICS_DROPPED_FRAMES) { SLOW }, *calm)
            val bare = imageAfter(SMOOTH, *LongArray(Goutte.CAUSTICS_DROPPED_FRAMES + Goutte.SILURES_DROPPED_FRAMES) { SLOW }, *calm)
            assertFalse(smooth.contentEquals(noCaustics), "les caustiques restent dessinées sur un appareil trop lent")
            assertFalse(noCaustics.contentEquals(bare), "les silures restent dessinés sur un appareil trop lent")
            // Sans caustiques ni silures, une autre lenteur mène à la même image : plus rien d'autre n'en dépend.
            assertTrue(bare.contentEquals(imageAfter(SMOOTH, FROZEN, FROZEN, FROZEN, *calm)))
        }

    private companion object {
        const val AT = 20_000L

        /** Les caustiques sont à leur plein, les silures nagent, la goutte n'est pas tombée. */
        const val U = 0.45f
        const val PLAYED = 1_350L
        const val SMOOTH = 16L
        const val SLOW = 40L
        const val FROZEN = 800L

        /** Assez d'images à l'heure pour que le fondu des silures soit fini. */
        const val SETTLE = 30
    }
}
