package tech.foyang.pisca.core.designsystem.opening

import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** L'ouverture s'allège quand l'appareil perd des images (identite.md §5.5) : les caustiques, puis les silures. */
class FrameWatchTest {
    private val watch = FrameWatch()
    private var now = 0L

    private fun play(
        frames: Int,
        gap: Long,
    ) = repeat(frames) {
        now += gap
        watch.watch(now)
    }

    private fun start() = watch.watch(now)

    @Test
    fun `des images régulières gardent tout`() {
        start()
        play(200, SMOOTH)
        assertFalse(watch.causticsDropped)
        assertEquals(1f, watch.siluresPresence(now))
    }

    @Test
    fun `des images perdues éteignent les caustiques d'abord, pour de bon`() {
        start()
        play(Goutte.CAUSTICS_DROPPED_FRAMES, SLOW)
        assertTrue(watch.causticsDropped)
        play(60, SMOOTH)
        assertTrue(watch.causticsDropped)
        assertEquals(1f, watch.siluresPresence(now), "les silures restent si l'appareil suit sans les caustiques")
    }

    @Test
    fun `sans les caustiques, encore trop lent, les silures s'effacent en fondu et ne reviennent pas`() {
        start()
        play(Goutte.CAUSTICS_DROPPED_FRAMES + Goutte.SILURES_DROPPED_FRAMES - 1, SLOW)
        assertEquals(1f, watch.siluresPresence(now + Goutte.SILURES_LEAVE_MS))
        play(1, SLOW)
        assertEquals(1f, watch.siluresPresence(now))
        assertEquals(0.5f, watch.siluresPresence(now + Goutte.SILURES_LEAVE_MS / 2), 0.01f)
        play(60, SMOOTH)
        assertEquals(0f, watch.siluresPresence(now))
    }

    @Test
    fun `à deux secondes par image, la troisième image est déjà sans caustiques ni silures à venir`() {
        start()
        play(1, FROZEN)
        assertTrue(watch.causticsDropped)
        assertEquals(1f, watch.siluresPresence(now))
        play(1, FROZEN)
        assertEquals(0f, watch.siluresPresence(now + FROZEN))
    }

    private companion object {
        const val SMOOTH = 16L
        const val SLOW = Goutte.CAUSTICS_FRAME_BUDGET_MS + 1L
        const val FROZEN = 2_000L
    }
}
