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

    /** La première image, à froid : 492 ms sur le téléphone du fondateur, ici bien plus. */
    private fun start() {
        watch.watch(now)
        play(1, FROZEN)
    }

    @Test
    fun `une première image très lente, puis une cadence normale, gardent tout`() {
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
    fun `un seul à-coup éteint les caustiques, et garde les silures`() {
        start()
        play(20, SMOOTH)
        play(1, FROZEN)
        play(100, SMOOTH)
        assertTrue(watch.causticsDropped)
        assertEquals(1f, watch.siluresPresence(now + FROZEN))
    }

    @Test
    fun `des à-coups séparés par des images à l'heure gardent les silures`() {
        start()
        repeat(10) {
            play(1, FROZEN)
            play(1, SMOOTH)
            play(Goutte.SILURES_DROPPED_FRAMES - 1, SLOW)
            play(1, SMOOTH)
        }
        assertEquals(1f, watch.siluresPresence(now + FROZEN))
    }

    @Test
    fun `à deux secondes par image, les silures partent dès la deuxième image comptée`() {
        start()
        play(1, FROZEN)
        assertTrue(watch.causticsDropped)
        assertEquals(1f, watch.siluresPresence(now + FROZEN))
        play(1, FROZEN)
        assertEquals(1f, watch.siluresPresence(now), "ils partent en fondu, pas d'un coup")
        assertEquals(0f, watch.siluresPresence(now + FROZEN))
    }

    private companion object {
        const val SMOOTH = 16L
        const val SLOW = Goutte.CAUSTICS_FRAME_BUDGET_MS + 1L
        const val FROZEN = 2_000L
    }
}
