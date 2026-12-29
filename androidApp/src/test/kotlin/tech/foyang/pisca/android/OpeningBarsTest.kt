package tech.foyang.pisca.android

import android.graphics.Color
import android.os.Looper
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import tech.foyang.pisca.R

/**
 * Un téléphone en clair. L'heure et la batterie sont claires, toujours : sous l'ouverture puis sous l'en-tête, il y a de
 * l'eau sombre. Les boutons de navigation sont clairs sur l'ouverture, puis sombres sur l'app. Jamais de voile du système.
 */
@RunWith(RobolectricTestRunner::class)
class OpeningBarsTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    /** Avant même la première image de l'app : le splash du système est déjà sombre. */
    @Test
    fun `des la creation de l'activite, les barres sont claires`() {
        val created = Robolectric.buildActivity(MainActivity::class.java).create()
        val window = created.get().window
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(bars.isAppearanceLightStatusBars)
        assertFalse(bars.isAppearanceLightNavigationBars)
        created.close()
    }

    /** Android 7 ne sait pas assombrir les boutons : c'est leur fond qui le fait, sur l'app en clair seulement. */
    @Test
    @Config(sdk = [24])
    @Suppress("DEPRECATION")
    fun `sur Android 7, une teinte garde les boutons blancs lisibles sur l'app en clair`() {
        rule.mainClock.autoAdvance = false
        waitUntil { opened() }
        assertEquals(Color.TRANSPARENT, rule.activity.window.navigationBarColor)
        rule.onNode(hasContentDescription(OPENING)).performClick()
        waitUntil { !opened() }
        waitUntil { rule.activity.window.navigationBarColor == rule.activity.getColor(R.color.navigation_scrim) }
    }

    @Test
    fun `l'heure reste claire apres l'ouverture, les boutons suivent alors l'app`() {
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
        waitUntil { bars().isAppearanceLightNavigationBars }
        assertOnLightApp()

        // Une rotation ne repasse pas par les barres de l'ouverture.
        rule.activityRule.scenario.recreate()
        repeat(FRAMES) { pump() }
        assertOnLightApp()
    }

    private fun assertOnLightApp() {
        assertFalse("l'heure est sombre sur l'eau", bars().isAppearanceLightStatusBars)
        assertTrue("des boutons blancs sur l'app en clair", bars().isAppearanceLightNavigationBars)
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
