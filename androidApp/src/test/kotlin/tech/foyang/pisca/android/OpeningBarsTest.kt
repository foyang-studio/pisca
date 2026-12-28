package tech.foyang.pisca.android

import android.os.Looper
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * L'heure, la batterie et les boutons de navigation, sur un téléphone en clair : clairs pendant toute l'ouverture, qui est
 * sombre, puis sombres sur l'app. Le système ne pose aucun voile derrière eux.
 */
@RunWith(RobolectricTestRunner::class)
class OpeningBarsTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `les barres restent claires jusqu'au bout de l'ouverture, puis suivent l'app`() {
        rule.mainClock.autoAdvance = false
        waitUntil { opened() }
        repeat(FRAMES) {
            pump()
            assertOnDark()
        }
        rule.onNode(hasContentDescription(OPENING)).performClick()
        while (opened()) {
            assertOnDark()
            pump()
        }
        waitUntil { bars().isAppearanceLightStatusBars }
        assertTrue("des boutons blancs sur l'app en clair", bars().isAppearanceLightNavigationBars)
        assertNoScrim()

        // Une rotation ne repasse pas par les barres de l'ouverture.
        rule.activityRule.scenario.recreate()
        repeat(FRAMES) { pump() }
        assertTrue(bars().isAppearanceLightStatusBars)
        assertNoScrim()
    }

    private fun assertOnDark() {
        assertFalse("l'heure est sombre sur l'ouverture", bars().isAppearanceLightStatusBars)
        assertFalse("les boutons sont sombres sur l'ouverture", bars().isAppearanceLightNavigationBars)
        assertNoScrim()
    }

    private fun assertNoScrim() =
        assertFalse("le système voile la barre de navigation", rule.activity.window.isNavigationBarContrastEnforced)

    private fun bars(): WindowInsetsControllerCompat = rule.activity.window.let { WindowCompat.getInsetsController(it, it.decorView) }

    private fun opened() = rule.onAllNodes(hasContentDescription(OPENING)).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    private fun pump() {
        rule.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(FRAME_MILLIS)
    }

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "l'ouverture n'a pas suivi son cours" }
            pump()
        }
    }

    private companion object {
        const val OPENING = "Pisca"
        const val FRAMES = 30
        const val FRAME_MILLIS = 5L
        const val TIMEOUT = 15_000L
    }
}
