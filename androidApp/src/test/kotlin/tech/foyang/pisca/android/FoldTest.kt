package tech.foyang.pisca.android

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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

    /** Chaque genre d'écran : les trois destinations, un formulaire et sa question, la recherche. */
    private fun everywhere(check: () -> Unit) {
        check()
        walk.select("Bacs", "Tes bacs")
        walk.waitFor(hasText(EMPTY))
        check()
        walk.select("Ma ferme")
        check()
        walk.tap("Ferme")
        walk.waitFor(name)
        check()
        rule.onNode(name).performTextInput("Ferme du puits")
        walk.waitFor(hasText("Ferme du puits"))
        rule.onNode(hasContentDescription("Retour")).performClick()
        walk.waitFor(hasText(LEAVE))
        walk.settle()
        check()
        walk.tap("Quitter")
        walk.waitFor(walk.title("Ma ferme"))
        rule.onAllNodes(hasContentDescription("Recherche")).onFirst().performClick()
        walk.waitFor(hasSetTextAction())
        check()
    }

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

    private companion object {
        const val WIDTH = 840f
        const val HEIGHT = 900f
        const val CENTER_X = WIDTH / 2
        const val CENTER_Y = HEIGHT / 2
        const val HALF = 10f
        const val EMPTY = "Aucun lot dans ce bac"
        const val LEAVE = "Quitter sans enregistrer ?"
    }
}
