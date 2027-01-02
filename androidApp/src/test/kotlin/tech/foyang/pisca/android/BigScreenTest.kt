package tech.foyang.pisca.android

import android.view.ViewGroup
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Le côté de la barre suit la fenêtre, pas le clavier ; tourner ou déplier ne perd ni l'écran ni la saisie. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w520dp-h560dp-mdpi")
class BigScreenTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private val walk = FarmWalk(rule)

    /** 560 dp de haut : en bas. Il en reste 300 au-dessus du clavier : mesurée là, la barre passerait à gauche. */
    @Test
    fun `le clavier ne change pas la barre de cote`() {
        walk.toToday()
        assertEquals(TABS, walk.tabs())
        keyboard(KEYBOARD)
        walk.settle()
        assertEquals("la barre du bas s'efface, elle ne passe pas à gauche", 0, walk.tabs())
        keyboard(0)
        walk.settle()
        assertEquals(TABS, walk.tabs())
    }

    @Test
    fun `deplier puis replier garde l'ecran ouvert et la saisie en cours`() {
        walk.toToday()
        walk.select("Ma ferme")
        walk.tapRow("Ferme")
        walk.waitFor(name)
        rule.onNode(name).performTextInput("Ferme du puits")
        walk.waitFor(hasText("Ferme du puits"))
        assertEquals("en bas, un écran profond n'a pas de barre", 0, walk.tabs())

        resize("w900dp-h800dp")
        walk.waitFor(hasText("Ferme du puits") and hasSetTextAction())
        assertEquals("à gauche, elle est toujours là", TABS, walk.tabs())

        resize("w360dp-h780dp")
        walk.waitFor(hasText("Ferme du puits") and hasSetTextAction())
        assertEquals(0, walk.tabs())
        rule.onNode(hasContentDescription("Retour")).performClick()
        walk.waitFor(hasText("Quitter sans enregistrer ?"))
    }

    /** La fiche du premier bac s'est ouverte d'office : repliée, l'app revient à la liste. */
    @Test
    fun `la fiche ouverte d'office ne remplace pas la liste en repliant`() {
        walk.toToday()
        resize("w900dp-h800dp")
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(hasText(EMPTY))
        resize("w360dp-h780dp")
        walk.waitFor(walk.title("Tes bacs"))
        walk.settle()
        assertEquals(0, walk.count(hasText(EMPTY)))
    }

    /** La flèche ne fermerait que la fiche, et montrerait celle d'un autre bac. */
    @Test
    fun `a cote de la liste, la fiche n'a pas de fleche, et l'aide n'est qu'une fois`() {
        walk.toToday()
        resize("w900dp-h800dp")
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(hasText(EMPTY))
        for (icon in listOf("Recherche", "Aide sur cet écran")) assertEquals(icon, 1, walk.count(hasContentDescription(icon)))
        assertEquals(0, walk.count(hasContentDescription("Retour")))
        resize("w360dp-h780dp")
        walk.tap("Bac 1")
        walk.waitFor(hasText(EMPTY))
        walk.waitFor(hasContentDescription("Retour"))
    }

    private fun resize(qualifiers: String) {
        RuntimeEnvironment.setQualifiers("+$qualifiers")
        rule.activityRule.scenario.recreate()
        walk.settle()
    }

    private fun keyboard(height: Int) {
        rule.runOnUiThread {
            val app = rule.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
            val insets = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, height)).build()
            ViewCompat.dispatchApplyWindowInsets(app, insets)
        }
        rule.waitForIdle()
    }

    private val name = hasText("Nom de ta ferme") and hasSetTextAction()

    private companion object {
        const val TABS = 3
        const val KEYBOARD = 260
        const val EMPTY = "Aucun lot dans ce bac"
    }
}
