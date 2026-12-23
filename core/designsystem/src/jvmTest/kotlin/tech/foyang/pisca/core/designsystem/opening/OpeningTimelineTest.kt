package tech.foyang.pisca.core.designsystem.opening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Le déroulé de l'ouverture (ADR-004, identite.md §5.2), sur l'horloge du processus. */
class OpeningTimelineTest {
    private val long = OpeningTimeline(OpeningVersion.Long, relayMillis = 350)

    @Test
    fun `le dévoilement commence au plafond moins sa durée quand les données sont prêtes tôt`() {
        assertEquals(1_180, long.revealAt(dataReadyAt = 700, tapAt = null))
        assertEquals(1_400, long.revealAt(700, null)!! + OpeningTimeline.HANDOFF)
    }

    @Test
    fun `des données lentes repoussent le dévoilement, jamais l'animation`() {
        assertEquals(2_000, long.revealAt(dataReadyAt = 2_000, tapAt = null))
        val frame = long.frameAt(now = 1_500, dataReadyAt = null)
        assertEquals(1f, frame.progress)
        assertEquals(320, frame.holdMillis)
        assertNull(frame.revealProgress)
    }

    @Test
    fun `un toucher avance le dévoilement, pas avant les données`() {
        assertEquals(600, long.revealAt(dataReadyAt = 500, tapAt = 600))
        assertEquals(900, long.revealAt(dataReadyAt = 900, tapAt = 600))
        assertNull(long.revealAt(dataReadyAt = null, tapAt = 600))
    }

    @Test
    fun `avant le relais, l'image est celle du splash système`() {
        assertEquals(OpeningScene.System, long.frameAt(now = 100, dataReadyAt = 700).scene)
        assertEquals(OpeningScene.Animated, long.frameAt(now = 351, dataReadyAt = 700).scene)
    }

    @Test
    fun `un appareil lent comprime l'animation dans le temps qui reste`() {
        val slow = OpeningTimeline(OpeningVersion.Long, relayMillis = 900)
        val mid = slow.frameAt(now = 1_040, dataReadyAt = 0)
        assertEquals(0.5f, mid.progress, 0.001f)
        val late = OpeningTimeline(OpeningVersion.Short, relayMillis = 600)
        assertEquals(1f, late.frameAt(now = 600, dataReadyAt = 0).progress)
    }

    @Test
    fun `la version courte tient en 700 ms, dévoilement compris`() {
        val short = OpeningTimeline(OpeningVersion.Short, relayMillis = 200)
        val reveal = short.revealAt(dataReadyAt = 100, tapAt = null)!!
        assertEquals(700, reveal + OpeningTimeline.HANDOFF)
        assertTrue(short.frameAt(now = 700, dataReadyAt = 100).isDone)
    }

    @Test
    fun `le mouvement réduit montre la composition finale et se dévoile en fondu dès les données`() {
        val still = OpeningTimeline(OpeningVersion.Static, relayMillis = 200)
        val frame = still.frameAt(now = 300, dataReadyAt = 250)
        assertEquals(OpeningScene.Static, frame.scene)
        assertEquals(OpeningReveal.Fade, frame.reveal)
        assertTrue(frame.isRevealing)
    }

    @Test
    fun `un lancement direct ne joue pas d'ouverture`() {
        val direct = OpeningTimeline(OpeningVersion.None, relayMillis = 200)
        val before = direct.frameAt(now = 250, dataReadyAt = null)
        assertEquals(OpeningScene.System, before.scene)
        assertFalse(before.isRevealing)
        assertEquals(OpeningReveal.Fade, direct.frameAt(now = 300, dataReadyAt = 280).reveal)
    }

    @Test
    fun `aujourd'hui répond dès le début du dévoilement`() {
        val frame = long.frameAt(now = 1_181, dataReadyAt = 700)
        assertTrue(frame.isRevealing)
        assertFalse(frame.isDone)
    }

    @Test
    fun `les ressorts du splash se posent et finissent à 1`() {
        assertEquals(0f, Easings.defaultSpatial(0f))
        assertEquals(1f, Easings.defaultSpatial(1f))
        assertTrue(Easings.fastSpatial.settleMillis in 100.0..600.0)
        assertTrue(Easings.slowEffects(0.5f) in 0f..1f)
    }

    @Test
    fun `le sonar ne se dessine pas pendant un dévoilement à l'heure`() {
        val frame = long.frameAt(now = 1_290, dataReadyAt = 700)
        assertTrue(frame.isRevealing)
        assertNull(frame.holdMillis)
    }

    @Test
    fun `le sonar s'arrête quand le dévoilement des données lentes commence`() {
        assertEquals(620, long.frameAt(now = 1_800, dataReadyAt = null).holdMillis)
        assertNull(long.frameAt(now = 2_050, dataReadyAt = 2_000).holdMillis)
    }

    @Test
    fun `un toucher tardif ne retarde jamais le dévoilement`() {
        assertEquals(1_180, long.revealAt(dataReadyAt = 700, tapAt = 1_300))
        assertEquals(2_000, long.revealAt(dataReadyAt = 2_000, tapAt = 2_500))
    }
}
