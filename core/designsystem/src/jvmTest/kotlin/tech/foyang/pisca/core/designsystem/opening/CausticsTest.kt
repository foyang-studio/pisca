package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Size
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Les caustiques s'éteignent quand l'appareil perd des images (identite.md §5.5). */
class CausticsTest {
    private val size = Size(360f, 780f)

    @Test
    fun `des images régulières gardent les caustiques`() {
        val caustics = Caustics(size, unit = 1f)
        repeat(60) { caustics.watch(it * 16L) }
        assertFalse(caustics.dropped)
    }

    @Test
    fun `des images perdues éteignent les caustiques pour de bon`() {
        val caustics = Caustics(size, unit = 1f)
        val slow = Goutte.CAUSTICS_FRAME_BUDGET_MS + 1L
        repeat(Goutte.CAUSTICS_DROPPED_FRAMES + 1) { caustics.watch(it * slow) }
        assertTrue(caustics.dropped)
        val later = slow * (Goutte.CAUSTICS_DROPPED_FRAMES + 1)
        repeat(30) { caustics.watch(later + it * 16L) }
        assertTrue(caustics.dropped)
    }
}
