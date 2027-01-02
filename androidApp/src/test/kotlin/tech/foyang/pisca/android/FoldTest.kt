package tech.foyang.pisca.android

import android.view.ViewGroup
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.window.layout.FoldingFeature
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Un pliable à moitié ouvert : rien d'important sous la pliure, donnée par le système comme sur un vrai appareil.
 *
 * « Important » : tout texte, tout champ, tout dessin qui se dit, tout ce qui se touche. L'eau et ses silures sont un décor.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w840dp-h900dp-mdpi")
class FoldTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val windows = WindowLayoutInfoPublisherRule()

    @get:Rule(order = 2)
    val rule = createAndroidComposeRule<MainActivity>()

    private val walk = FarmWalk(rule)

    @Test
    fun `pliure verticale, aucun ecran ne met rien d'important dessous`() {
        walk.toToday()
        fold(FoldingFeature.Orientation.VERTICAL)
        everywhere { assertClear(Rect(CENTER_X - HALF, 0f, CENTER_X + HALF, HEIGHT)) }
    }

    @Test
    fun `pliure horizontale, aucun ecran ne met rien d'important dessous`() {
        walk.toToday()
        fold(FoldingFeature.Orientation.HORIZONTAL)
        everywhere { assertClear(Rect(0f, CENTER_Y - HALF, WIDTH, CENTER_Y + HALF)) }
    }

    /** La liste à gauche, la fiche à droite, et la barre du côté de la liste. */
    @Test
    fun `pliure verticale, Bacs se sert des deux cotes`() {
        walk.toToday()
        fold(FoldingFeature.Orientation.VERTICAL)
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(hasText(EMPTY))
        assertTrue(bounds(walk.title("Tes bacs")).right <= CENTER_X - HALF)
        assertTrue(bounds(hasText(EMPTY)).left >= CENTER_X + HALF)
    }

    /** Le système compte à partir du coin de la fenêtre, l'app commence sous l'heure et à côté de l'encoche. */
    @Test
    fun `l'heure et l'encoche ne decalent pas la pliure`() {
        walk.toToday()
        fold(FoldingFeature.Orientation.HORIZONTAL)
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(walk.title("Bac 1"))
        val below = bounds(walk.title("Bac 1")).top
        assertTrue(below >= CENTER_Y + HALF)
        bars(left = 0, top = CLOCK)
        assertEquals(below, bounds(walk.title("Bac 1")).top)

        bars(left = 0, top = 0)
        fold(FoldingFeature.Orientation.VERTICAL)
        val after = bounds(walk.title("Bac 1")).left
        assertTrue(after >= CENTER_X + HALF)
        bars(left = CLOCK, top = 0)
        assertEquals(after, bounds(walk.title("Bac 1")).left)
    }

    private fun bars(
        left: Int,
        top: Int,
    ) {
        rule.runOnUiThread {
            val app = rule.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
            val insets = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(left, top, 0, 0)).build()
            ViewCompat.dispatchApplyWindowInsets(app, insets)
        }
        walk.settle()
    }

    /** Un pli à plat n'est pas une pliure : l'écran reste entier. */
    @Test
    fun `deplie a plat, rien ne change`() {
        walk.toToday()
        val before = bounds(walk.title("Aujourd’hui"))
        fold(FoldingFeature.Orientation.VERTICAL, FoldingFeature.State.FLAT, size = 0)
        assertEquals(before, bounds(walk.title("Aujourd’hui")))
    }

    private fun fold(
        orientation: FoldingFeature.Orientation,
        state: FoldingFeature.State = FoldingFeature.State.HALF_OPENED,
        size: Int = HALF.toInt() * 2,
    ) {
        val feature = FoldingFeature(rule.activity, size = size, state = state, orientation = orientation)
        windows.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(feature)))
        walk.settle()
    }

    /** Chaque écran de l'app une fois l'accueil fini, ses questions et son calendrier compris. */
    private fun everywhere(check: () -> Unit) {
        check()
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(hasText(EMPTY))
        check()
        batch(check)
        walk.select("Ma ferme")
        check()
        farm(check)
        for ((row, title) in listOf("Apparence" to "Apparence", "Toute l’aide" to "Aide")) {
            walk.tap(row)
            walk.waitFor(walk.title(title))
            check()
            if (title == "Aide") article(check)
            back()
            walk.waitFor(walk.title("Ma ferme"))
        }
        rule.onAllNodes(hasContentDescription("Recherche")).onFirst().performClick()
        walk.waitFor(hasSetTextAction())
        check()
    }

    /** L'écran d'un lot, son calendrier, et la question posée avant de perdre la saisie. */
    private fun batch(check: () -> Unit) {
        walk.tap("Mettre un lot dans ce bac")
        walk.waitFor(count)
        check()
        rule.onNode(date and hasClickAction()).performScrollTo().performClick()
        walk.waitFor(hasText("Annuler"))
        check()
        walk.tap("Annuler")
        rule.onNode(count).performScrollTo().performTextInput("240")
        leave(check)
        walk.waitFor(hasText(EMPTY))
    }

    private fun farm(check: () -> Unit) {
        walk.tap("Ferme")
        walk.waitFor(name)
        check()
        rule.onNode(name).performTextInput("Ferme du puits")
        walk.waitFor(hasText("Ferme du puits"))
        leave(check)
        walk.waitFor(walk.title("Ma ferme"))
    }

    private fun article(check: () -> Unit) {
        walk.tap(ARTICLE)
        walk.waitFor(walk.title(ARTICLE))
        check()
        back()
        walk.waitFor(walk.title("Aide"))
    }

    private fun leave(check: () -> Unit) {
        walk.settle()
        back()
        walk.waitFor(hasText(LEAVE))
        check()
        walk.tap("Quitter")
    }

    private fun back() = rule.onNode(hasContentDescription("Retour")).performClick()

    private fun assertClear(fold: Rect) {
        walk.settle()
        val important = rule.onAllNodes(important, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("l'écran est vide", important.size > 3)
        val under = important.filter { it.boundsInWindow.run { width > 0 && height > 0 && overlaps(fold) } }
        assertTrue("sous la pliure $fold : ${under.map { it.said() to it.boundsInWindow }}", under.isEmpty())
    }

    private val important =
        SemanticsMatcher("important") { node ->
            listOf(SemanticsProperties.Text, SemanticsProperties.EditableText, SemanticsProperties.ContentDescription)
                .any { it in node.config } || SemanticsActions.OnClick in node.config
        }

    private fun SemanticsNode.said(): Any? =
        config.getOrNull(SemanticsProperties.Text) ?: config.getOrNull(SemanticsProperties.ContentDescription)

    private fun bounds(matcher: SemanticsMatcher): Rect = rule.onNode(matcher).fetchSemanticsNode().boundsInWindow

    private val name = hasText("Nom de ta ferme") and hasSetTextAction()

    private val count = hasText("Nombre") and hasSetTextAction()

    /** « 2 janvier 2027 » : la date proposée, celle du jour. */
    private val date =
        SemanticsMatcher("une date écrite") { node ->
            node.config
                .getOrNull(SemanticsProperties.Text)
                .orEmpty()
                .any { WRITTEN_DATE.matches(it.text) }
        }

    private companion object {
        val WRITTEN_DATE = Regex("""\d+(er)? \p{L}+ \d{4}""")
        const val ARTICLE = "Lire l’écran Aujourd’hui"
        const val WIDTH = 840f
        const val HEIGHT = 900f
        const val CENTER_X = WIDTH / 2
        const val CENTER_Y = HEIGHT / 2
        const val HALF = 10f
        const val CLOCK = 40
        const val EMPTY = "Aucun lot dans ce bac"
        const val LEAVE = "Quitter sans enregistrer ?"
    }
}
