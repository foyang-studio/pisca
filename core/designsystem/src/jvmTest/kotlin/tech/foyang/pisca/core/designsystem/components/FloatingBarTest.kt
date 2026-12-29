package tech.foyang.pisca.core.designsystem.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.color.resolveScenery
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La barre (ADR-017) : des onglets pour TalkBack, des cases assez grandes, aucun nom coupé. */
@OptIn(ExperimentalTestApi::class)
class FloatingBarTest {
    private val names = listOf("Aujourd’hui", "Bacs", "Argent", "Ma ferme")
    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun bar(
        fontScale: Float = 1f,
        shown: List<String> = names,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 360, height = 640) {
        var selected by mutableIntStateOf(0)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                val items = shown.map { FloatingBarItem(PiscaIcons.Water, it) }
                PiscaTheme { FloatingBar(items, selected, { selected = it }, Modifier.width(328.dp)) }
            }
        }
        check()
    }

    @Test
    fun `chaque destination est un onglet, et une seule est choisie`() =
        bar {
            onAllNodes(tab).assertCountEquals(names.size)
            for (name in names) {
                onNode(hasText(name)).assertHeightIsAtLeast(48.dp).performClick()
                for (other in names) onNode(hasText(other)).run { if (other == name) assertIsSelected() else assertIsNotSelected() }
            }
        }

    /** Aujourd'hui et Ma ferme d'abord, Bacs ensuite, Argent en M3 : la barre grandit sans rien refaire. */
    @Test
    fun `deux, trois ou quatre destinations se partagent la largeur a parts egales`() {
        for (shown in listOf(names - listOf("Bacs", "Argent"), names - "Argent", names)) {
            bar(shown = shown) {
                val cells = shown.map { onNode(hasText(it)).getUnclippedBoundsInRoot() }
                assertEquals(1, cells.map { it.top }.toSet().size, "$shown : une seule rangée")
                assertEquals(1, cells.map { it.right - it.left }.toSet().size, "$shown : des cases égales")
                assertEquals(cells.sortedBy { it.left }, cells, "$shown : dans l'ordre")
            }
        }
    }

    @Test
    fun `a 200 pour cent, deux rangees, et aucun nom coupe`() =
        bar(fontScale = 2f) {
            val rows = names.map { onNode(hasText(it)).getUnclippedBoundsInRoot().top }
            assertEquals(2, rows.toSet().size)
            assertEquals(rows[0], rows[1])
            for (name in names) {
                val layout = mutableListOf<TextLayoutResult>()
                val node = onNode(hasText(name)).fetchSemanticsNode()
                val read = checkNotNull(node.config[SemanticsActions.GetTextLayoutResult].action)
                assertTrue(read(layout))
                assertEquals(1, layout.single().lineCount, name)
                assertFalse(layout.single().hasVisualOverflow, name)
            }
        }

    /** La barre laisse deviner le contenu : au pire, une page blanche dessous ne doit pas rendre ses noms illisibles. */
    @Test
    fun `les noms se lisent dans chaque palette, meme sur une page blanche`() {
        for (palette in PiscaPalette.entries) {
            for (dark in listOf(true, false)) {
                val water = resolveScenery(palette, dark, DynamicColorTokens.previewSeed).header
                val fill = water.top.copy(alpha = PiscaComponentTokens.FloatingBar.FILL_OPACITY).compositeOver(Color.White)
                for (behind in listOf(fill, water.bottom)) {
                    val ratio = (water.content.luminance() + FLARE) / (behind.luminance() + FLARE)
                    assertTrue(ratio >= READABLE, "$palette, sombre $dark : $ratio")
                }
            }
        }
    }

    private companion object {
        const val FLARE = 0.05f
        const val READABLE = 4.5f
    }
}
