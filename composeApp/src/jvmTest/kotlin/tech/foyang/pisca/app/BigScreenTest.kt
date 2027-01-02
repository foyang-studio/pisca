package tech.foyang.pisca.app

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.ui.screen.WindowFold
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Ce qu'une grande fenêtre promet : rien sous la barre, une seule loupe, le plus grand bac dans la fiche (ADR-017). */
@OptIn(ExperimentalTestApi::class)
class BigScreenTest {
    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    private val words = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
    private val search = hasContentDescription("Recherche")

    private fun show(
        screen: BigScreen,
        width: Int = 1280,
        height: Int = 800,
        mode: ScreenPreviewMode = ScreenPreviewMode.Light,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = width, height = height) {
        setContent { screen.Show(mode) }
        waitForIdle()
        check()
    }

    private fun ComposeUiTest.nodes(matcher: SemanticsMatcher) = onAllNodes(matcher).fetchSemanticsNodes()

    private fun ComposeUiTest.one(matcher: SemanticsMatcher) = nodes(matcher).single().boundsInRoot

    /** Rien de ce qui se lit ou se touche n'est sous la barre de gauche. */
    private fun ComposeUiTest.clearOfBar() {
        val bar = nodes(tab).maxOf { it.boundsInRoot.right }
        val others = nodes(words or hasClickAction()).filter { Role.Tab != it.config.getOrNull(SemanticsProperties.Role) }
        assertTrue(others.size > 2, "écran vide")
        assertEquals(emptyList(), others.map { it.boundsInRoot }.filter { it.width > 0 && it.left < bar })
    }

    @Test
    fun `la liste, la fiche seule et la page vide commencent apres la barre`() {
        show(BigScreen(1280, 800, Destination.Tanks)) { clearOfBar() }
        show(BigScreen(1280, 800, Destination.Tanks, empty = true)) { clearOfBar() }
        for (sheet in listOf(false, true)) {
            val screen = BigScreen(1280, 800, Destination.Tanks).apply { if (sheet) openSheet() }
            show(screen, mode = ScreenPreviewMode.Largest) { clearOfBar() }
        }
    }

    /** À droite d'une pliure, la barre est loin : sa place ne s'ajoute pas à la marge. */
    @Test
    fun `de l'autre cote d'une pliure, l'ecran ne laisse pas de place a la barre`() {
        val start = (BigScreen.FOLD + BigScreen.HALF + MARGIN).toFloat()
        val today = BigScreen(840, 900, Destination.Today, BigScreen.upright)
        show(today, 840, 900) { assertEquals(start, one(isHeading() and hasText("Aujourd’hui")).left) }
        val tanks = BigScreen(840, 900, Destination.Tanks, BigScreen.upright)
        show(tanks, 840, 900) { assertEquals(start, one(isHeading() and hasText("Bac 1")).left) }
    }

    /** Côte à côte sans pliure : la marge de la liste, puis celle de la fiche, et rien d'autre entre les deux. */
    @Test
    fun `a cote de la liste, la fiche ne laisse pas une seconde place a la barre`() =
        show(BigScreen(1280, 800, Destination.Tanks)) {
            val card = one(hasText("Bac 1") and hasClickAction())
            assertEquals(card.right + 2 * MARGIN, one(isHeading() and hasText("Bac 1")).left, 1f)
        }

    @Test
    fun `un texte tres grossi n'a qu'un volet`() {
        for ((mode, beside) in mapOf(ScreenPreviewMode.Light to true, ScreenPreviewMode.Largest to false)) {
            val screen = BigScreen(1280, 800, Destination.Tanks)
            show(screen, mode = mode) { assertEquals(beside, screen.panes?.beside, "$mode") }
        }
    }

    @Test
    fun `une seule loupe et un seul point d'interrogation, en haut a droite`() {
        fun check(
            at: Destination,
            width: Int,
            height: Int,
            fold: WindowFold? = null,
        ) = show(BigScreen(width, height, at, fold), width, height) {
            for (icon in listOf(search, hasContentDescription("Aide sur cet écran"))) {
                val place = one(icon)
                assertTrue(place.right > width - CORNER && place.top < CORNER, "$at, $width x $height : $place")
            }
        }
        for (at in listOf(Destination.Tanks, Destination.Farm)) {
            check(at, 1280, 800)
            check(at, 673, 841)
            check(at, 840, 900, BigScreen.upright)
            check(at, 800, 840, BigScreen.flat)
        }
    }

    /** Posé à plat : les bacs en haut, la fiche en bas. Debout : la ferme à gauche, ses rubriques à droite. */
    @Test
    fun `Bacs et Ma ferme se servent des deux cotes de la pliure`() {
        val above = BigScreen.FOLD - BigScreen.HALF
        val below = BigScreen.FOLD + BigScreen.HALF
        show(BigScreen(800, 840, Destination.Tanks, BigScreen.flat), 800, 840) {
            assertTrue(one(isHeading() and hasText("Tes bacs")).bottom <= above)
            assertTrue(one(isHeading() and hasText("Bac 1")).top >= below)
            val cards = listOf("Bac 1", "Étang du bas").map { one(hasText(it) and hasClickAction()) }
            assertEquals(cards.first().top, cards.last().top, "deux bacs par rangée")
        }
        show(BigScreen(840, 900, Destination.Farm, BigScreen.upright), 840, 900) {
            assertTrue(one(isHeading() and hasText("Ma ferme")).right <= above)
            assertTrue(one(hasText("Apparence") and hasClickAction()).left >= below)
            clearOfBar()
        }
        show(BigScreen(800, 840, Destination.Farm, BigScreen.flat), 800, 840) {
            assertTrue(one(isHeading() and hasText("Ma ferme")).bottom <= above)
            assertTrue(one(hasText("Apparence") and hasClickAction()).top >= below)
        }
    }

    /** Le dessin n'a pas de mots : sa hauteur se lit entre ceux qui l'entourent. */
    @Test
    fun `le bac de la fiche est plus grand que celui de la liste`() =
        show(BigScreen(1280, 800, Destination.Tanks)) {
            val card = one(hasText("Bac 1") and hasClickAction())
            val names = onAllNodes(hasText("Bac 1") and !isHeading(), useUnmergedTree = true).fetchSemanticsNodes()
            val listed = names.minOf { it.boundsInRoot.top } - card.top
            val volume = nodes(hasText("L d’eau", substring = true) and !hasClickAction()).single().boundsInRoot
            val drawn = nodes(hasText("Aucun lot dans ce bac")).single().boundsInRoot.top - volume.bottom
            assertTrue(drawn > listed + WAVE.value, "liste $listed, fiche $drawn")
        }

    private companion object {
        const val MARGIN = 16
        const val CORNER = 130
        val WAVE = 24.dp
    }
}
