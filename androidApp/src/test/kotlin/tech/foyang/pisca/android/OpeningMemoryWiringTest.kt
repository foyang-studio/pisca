package tech.foyang.pisca.android

import android.os.Looper
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

/**
 * L'ouverture longue se voit une fois par version de l'app (ADR-004). Chaque pièce a ses tests ; celui-ci joue leur
 * assemblage : vraie activité, vrai fichier. Le test avance lui-même l'horloge : il ne dépend pas de la vitesse du poste.
 */
@RunWith(RobolectricTestRunner::class)
class OpeningMemoryWiringTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createEmptyComposeRule()

    @Test
    fun `la deuxieme ouverture est la courte`() {
        rule.mainClock.autoAdvance = false
        assertTrue("la première ouverture n'est pas la longue", lastsMoreThan(BETWEEN))
        assertFalse("la deuxième ouverture n'est pas la courte", lastsMoreThan(BETWEEN))
    }

    /** Ouvre l'app et saute de [millis] : l'ouverture joue-t-elle encore ? Puis elle finit seule, et se retient. */
    private fun lastsMoreThan(millis: Long): Boolean =
        ActivityScenario.launch(MainActivity::class.java).use {
            pumpUntil { opening() == 1 }
            // La mémoire est lue dès les premières images ; la version choisie part de là.
            repeat(FIRST_FRAMES) { pump() }
            pump(millis)
            repeat(FIRST_FRAMES) { pump() }
            val playing = opening() == 1
            pump(millis)
            pumpUntil { opening() == 0 }
            // Le temps d'écrire ce qui a été vu.
            repeat(SETTLE_FRAMES) { pump() }
            playing
        }

    private fun opening() = rule.onAllNodes(hasContentDescription("Pisca")).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun pumpUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "l'ouverture n'a pas suivi son cours" }
            pump()
        }
    }

    private fun pump(millis: Long = FRAME_MILLIS) {
        ShadowSystemClock.advanceBy(Duration.ofMillis(millis))
        rule.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(REAL_MILLIS)
    }

    private companion object {
        /** Plus que l'ouverture courte (2 000 ms), moins que la longue (3 200 ms). */
        const val BETWEEN = 2_500L
        const val FRAME_MILLIS = 16L

        /** Le temps réel laissé au stockage, qui travaille sur un autre fil. */
        const val REAL_MILLIS = 10L
        const val FIRST_FRAMES = 10
        const val SETTLE_FRAMES = 20
        const val TIMEOUT = 20_000L
    }
}
