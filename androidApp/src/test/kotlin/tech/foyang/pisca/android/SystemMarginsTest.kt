package tech.foyang.pisca.android

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Les barres du système, l'encoche et le clavier ne recouvrent jamais l'app, et leur place n'est comptée qu'une fois.
 * Les images de la CI ont des marges nulles et ne peuvent pas le voir : les marges sont données ici, celles du téléphone
 * où le défaut est apparu (heure : 117 px).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class SystemMarginsTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    /** L'ouverture redessine à chaque image : le test avance l'horloge lui-même, le temps de la passer. */
    @Before
    fun passOpening() {
        rule.mainClock.autoAdvance = false
        waitUntil { count(hasContentDescription(OPENING)) == 1 }
        rule.onNode(hasContentDescription(OPENING)).performClick()
        waitUntil { count(hasContentDescription(OPENING)) == 0 && count(isHeading() and hasText(WELCOME)) == 1 }
        rule.mainClock.autoAdvance = true
        system()
    }

    @Test
    fun `l'en-tete descend sous l'heure et la batterie, d'une seule fois leur hauteur`() {
        val before = bounds(searchIcon)
        system(status = Insets.of(0, STATUS, 0, 0))
        assertEquals(before.top + STATUS, bounds(searchIcon).top, ROUNDING)
    }

    @Test
    fun `l'encoche en paysage decale l'ecran, a gauche comme a droite`() {
        val title = bounds(isHeading() and hasText(WELCOME)).left
        val icon = bounds(helpIcon).right
        system(cutout = Insets.of(CUTOUT, 0, CUTOUT, 0))
        assertEquals(title + CUTOUT, bounds(isHeading() and hasText(WELCOME)).left, ROUNDING)
        assertEquals(icon - CUTOUT, bounds(helpIcon).right, ROUNDING)
    }

    @Test
    fun `le dernier bouton s'arrete au-dessus de la barre de navigation, puis du clavier, sans les additionner`() {
        val gap = screenHeight() - buttonBottom()
        system(navigation = Insets.of(0, 0, 0, NAVIGATION))
        assertEquals(screenHeight() - NAVIGATION - gap, buttonBottom(), ROUNDING)
        system(navigation = Insets.of(0, 0, 0, NAVIGATION), keyboard = Insets.of(0, 0, 0, KEYBOARD))
        assertEquals(screenHeight() - KEYBOARD - gap, buttonBottom(), ROUNDING)
    }

    @Test
    fun `clavier ouvert sur le dernier champ, l'en-tete reste en place et le champ reste visible`() {
        // Sans ce mode, Android fait glisser toute la fenêtre : le titre passe sous l'heure. La JVM ne joue pas ce
        // glissement, on vérifie donc le mode lui-même.
        val adjust = rule.activity.window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST
        assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE, adjust)

        system(status = Insets.of(0, STATUS, 0, 0))
        WelcomeWalk.toTank(rule)
        rule.waitForIdle()
        val header = bounds(searchIcon)
        // Le nom du bac est le dernier champ de l'écran.
        val field = hasText("Nom du bac") and hasSetTextAction()
        rule.onNode(field).performScrollTo().performClick()
        system(status = Insets.of(0, STATUS, 0, 0), keyboard = Insets.of(0, 0, 0, SMALL_KEYBOARD))
        assertEquals(header, bounds(searchIcon))
        val visible = bounds(field)
        assertTrue("le champ $visible passe sous le clavier", visible.bottom <= screenHeight() - SMALL_KEYBOARD + ROUNDING)
        assertTrue("le champ $visible passe sous l'en-tête", visible.top >= header.bottom)
    }

    /** L'eau est sombre dans les deux thèmes : l'heure et la batterie restent claires, la barre du bas suit le thème. */
    @Test
    fun `l'heure et la batterie restent claires sur l'eau, en clair comme en sombre`() {
        for (dark in listOf(false, true)) {
            RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
            rule.activityRule.scenario.recreate()
            rule.waitForIdle()
            val bars = WindowCompat.getInsetsController(rule.activity.window, rule.activity.window.decorView)
            assertFalse("heure sombre sur l'eau (thème sombre : $dark)", bars.isAppearanceLightStatusBars)
            assertEquals("barre du bas (thème sombre : $dark)", !dark, bars.isAppearanceLightNavigationBars)
        }
    }

    /** L'eau de l'en-tête monte derrière l'heure, avec ses rais : sans elle, une bande unie s'arrêterait net dessous. */
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun `l'eau de l'en-tete monte jusqu'au bord de l'ecran`() {
        system(status = Insets.of(0, STATUS, 0, 0))
        assertTrue("une bande unie derrière l'heure", behindClock().toSet().size > 1)
    }

    /** Texte très grossi, l'en-tête défile : l'heure claire garde une eau sombre derrière elle, même en thème clair. */
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun `l'heure garde de l'eau derriere elle quand l'en-tete a defile`() {
        RuntimeEnvironment.setFontScale(LARGEST)
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        system(status = Insets.of(0, STATUS, 0, 0))
        rule.onNode(hasText("Continuer") and hasClickAction()).performScrollTo()
        rule.waitForIdle()
        val title = bounds(isHeading() and hasText(WELCOME))
        assertTrue("l'en-tête n'a pas défilé : $title", title.height == 0f || title.bottom <= STATUS)
        val lightest = behindClock().maxOf { Color.luminance(it) }
        assertTrue("fond trop clair derrière l'heure : $lightest", lightest < DEEP)
    }

    /** Les couleurs d'une ligne de l'écran, au milieu de la barre de l'heure. */
    private fun behindClock(): List<Int> {
        val screen = screenshot()
        return (0 until screen.width).map { screen.getPixel(it, STATUS / 2) }
    }

    /** L'eau monte derrière l'heure sans rien perdre en bas : sa vague entière finit sous la dernière ligne de l'en-tête. */
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test
    fun `avec une barre d'etat, l'en-tete garde toute son eau et sa vague`() {
        system(status = Insets.of(0, STATUS, 0, 0))
        val text = bounds(hasText(FIRST_STEP)).bottom.toInt()
        val screen = screenshot()
        val depths =
            (0 until screen.width).map { x ->
                (text until screen.height).first { y -> Color.luminance(screen.getPixel(x, y)) > LIGHT } - text
            }
        assertTrue("l'eau s'arrête à $depths px sous le texte", depths.min() > 0)
        assertTrue("pas de vague : ${depths.min()} à ${depths.max()} px", depths.max() - depths.min() >= WAVE)
    }

    private fun screenshot(): Bitmap {
        lateinit var image: Bitmap
        rule.runOnUiThread {
            val app = rule.activity.findViewById<ViewGroup>(android.R.id.content)
            image = Bitmap.createBitmap(app.width, app.height, Bitmap.Config.ARGB_8888)
            app.draw(Canvas(image))
        }
        return image
    }

    private val searchIcon = hasContentDescription("Recherche") and hasClickAction()
    private val helpIcon = hasContentDescription("Aide sur cet écran") and hasClickAction()

    /** Ce que le système dit occuper, donné à l'app comme il le ferait. */
    private fun system(
        status: Insets = NONE,
        navigation: Insets = NONE,
        cutout: Insets = NONE,
        keyboard: Insets = NONE,
    ) {
        rule.runOnUiThread {
            val app = rule.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
            val insets =
                WindowInsetsCompat
                    .Builder()
                    .setInsets(WindowInsetsCompat.Type.statusBars(), status)
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), navigation)
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), cutout)
                    .setInsets(WindowInsetsCompat.Type.ime(), keyboard)
                    .build()
            ViewCompat.dispatchApplyWindowInsets(app, insets)
        }
        rule.waitForIdle()
    }

    /** Le bouton de l'étape, posé en bas de l'écran. */
    private fun buttonBottom(): Float = bounds(hasText("Continuer") and hasClickAction()).bottom

    private fun screenHeight() =
        rule
            // La poignée du curseur de texte a sa propre fenêtre.
            .onAllNodes(isRoot())
            .onFirst()
            .fetchSemanticsNode()
            .size.height
            .toFloat()

    private fun bounds(matcher: SemanticsMatcher): Rect = rule.onNode(matcher).fetchSemanticsNode().boundsInRoot

    private fun count(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "l'ouverture n'a pas laissé place à l'accueil" }
            rule.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(FRAME_MILLIS)
        }
    }

    private companion object {
        val NONE: Insets = Insets.NONE
        const val STATUS = 117
        const val NAVIGATION = 60
        const val CUTOUT = 90
        const val KEYBOARD = 300
        const val SMALL_KEYBOARD = 180
        const val ROUNDING = 1f
        const val LARGEST = 2f
        const val DEEP = 0.1f
        const val TIMEOUT = 15_000L
        const val FRAME_MILLIS = 5L
        const val OPENING = "Pisca"
        const val WELCOME = "Bienvenue"
        const val FIRST_STEP = "Étape 1 sur 4"

        /** Plus clair que l'eau, plus sombre que le fond du thème clair. */
        const val LIGHT = 0.5f

        /** La vague ondule de 12 dp, soit 12 px ici ; un peu moins, car ses bords sont adoucis. */
        const val WAVE = 9
    }
}
