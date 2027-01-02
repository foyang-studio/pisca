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
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La barre (ADR-017) : des onglets pour TalkBack, des cases assez grandes, aucun nom coupé. */
@OptIn(ExperimentalTestApi::class)
class FloatingBarTest {
    private val names = listOf("Aujourd’hui", "Bacs", "Argent", "Ma ferme")
    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun bar(
        fontScale: Float = 1f,
        shown: List<String> = names,
        width: Int = WIDTH,
        pairing: PiscaTypePairing = PiscaTypePairing.Default,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 480, height = 640) {
        var selected by mutableIntStateOf(0)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                val items = shown.map { FloatingBarItem(PiscaIcons.Water, it) }
                PiscaTheme(typePairing = pairing) { FloatingBar(items, selected, { selected = it }, Modifier.width(width.dp)) }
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
    fun `a 360 dp, deux, trois ou quatre destinations tiennent sur une rangee, dans chaque police`() {
        val counts = listOf(names - listOf("Bacs", "Argent"), names - "Argent", names)
        for ((pairing, shown) in PiscaTypePairing.entries.flatMap { pairing -> counts.map { pairing to it } }) {
            bar(shown = shown, pairing = pairing) {
                val cells = shown.map { onNode(hasText(it)).getUnclippedBoundsInRoot() }
                assertEquals(1, cells.map { it.top }.toSet().size, "$pairing, $shown : une seule rangée")
                assertEquals(1, cells.map { it.right - it.left }.toSet().size, "$shown : des cases égales")
                assertEquals(cells.sortedBy { it.left }, cells, "$shown : dans l'ordre")
            }
        }
    }

    @Test
    fun `a 200 pour cent, deux rangees, et la derniere centree si elle est incomplete`() {
        bar(fontScale = 2f) {
            val cells = names.map { onNode(hasText(it)).getUnclippedBoundsInRoot() }
            assertEquals(listOf(cells[0].top, cells[0].top, cells[2].top, cells[2].top), cells.map { it.top })
            assertTrue(cells[2].top >= cells[0].bottom)
        }
        bar(fontScale = 2f, shown = names - "Argent") {
            val last = onNode(hasText("Ma ferme")).getUnclippedBoundsInRoot()
            assertEquals(WIDTH / 2f, (last.left + last.right).value / 2, 1f)
        }
    }

    /** La taille de l'app va jusqu'à 130 % sans que le texte compte comme « très grossi » : c'est la largeur qui décide. */
    @Test
    fun `aucun nom n'est coupe, quels que soient le nombre, la taille du texte et la largeur`() {
        for (shown in listOf(names - listOf("Bacs", "Argent"), names - "Argent", names)) {
            for (scale in listOf(1f, 1.3f, 1.5f, 2f)) {
                for (width in listOf(288, WIDTH, 480)) {
                    bar(scale, shown, width) {
                        for (name in shown) {
                            onNode(hasText(name)).performClick()
                            waitForIdle()
                            val layout = mutableListOf<TextLayoutResult>()
                            val node = onNode(hasText(name)).fetchSemanticsNode()
                            assertTrue(checkNotNull(node.config[SemanticsActions.GetTextLayoutResult].action)(layout))
                            val text = layout.single()
                            val needed = text.multiParagraph.maxIntrinsicWidth
                            val where = "$name, ${shown.size} à $scale sur $width : $needed dans ${text.size}, case ${node.size}"
                            assertEquals(1, text.lineCount, where)
                            // Pas hasVisualOverflow : le paragraphe relu ici garde la largeur de la barre, pas celle du nom.
                            assertTrue(needed <= text.size.width && text.size.width <= node.size.width, where)
                        }
                    }
                }
            }
        }
    }

    /** À gauche d'un grand écran : les noms s'empilent dans l'ordre, entiers, chacun dans une case d'au moins 56 dp. */
    @Test
    fun `verticale, chaque nom tient en gras dans sa case, a toute taille de texte`() {
        for ((pairing, scale) in PiscaTypePairing.entries.flatMap { pairing -> listOf(1f, 1.3f, 2f).map { pairing to it } }) {
            runDesktopComposeUiTest(width = 480, height = 640) {
                var selected by mutableIntStateOf(0)
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                        val items = names.map { FloatingBarItem(PiscaIcons.Water, it) }
                        PiscaTheme(typePairing = pairing) { FloatingBar(items, selected, { selected = it }, vertical = true) }
                    }
                }
                val cells =
                    names.map { name ->
                        onNode(hasText(name)).assertHeightIsAtLeast(56.dp).performClick().assertIsSelected()
                        val layout = mutableListOf<TextLayoutResult>()
                        val node = onNode(hasText(name)).fetchSemanticsNode()
                        assertTrue(checkNotNull(node.config[SemanticsActions.GetTextLayoutResult].action)(layout))
                        val text = layout.single()
                        assertEquals(1, text.lineCount, "$name, $pairing à $scale")
                        assertTrue(text.multiParagraph.maxIntrinsicWidth <= text.size.width, "$name, $pairing à $scale")
                        onNode(hasText(name)).getUnclippedBoundsInRoot()
                    }
                assertEquals(1, cells.map { it.left }.toSet().size)
                assertEquals(cells.sortedBy { it.top }, cells)
            }
        }
    }

    /** Dp par dp, la largeur passe par la limite où un nom tient en maigre et pas en gras : c'est le gras, choisi, qui serait coupé. */
    @Test
    fun `le nom choisi tient a la limite exacte d'une rangee`() {
        var width by mutableIntStateOf(WIDTH)
        runDesktopComposeUiTest(width = 480, height = 640) {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f, 1f)) {
                    PiscaTheme { FloatingBar(names.map { FloatingBarItem(PiscaIcons.Water, it) }, 0, {}, Modifier.width(width.dp)) }
                }
            }
            val rows = mutableSetOf<Int>()
            for (step in WIDTH downTo WIDTH / 2) {
                runOnIdle { width = step }
                waitForIdle()
                val layout = mutableListOf<TextLayoutResult>()
                val node = onNode(hasText(names.first())).fetchSemanticsNode()
                assertTrue(checkNotNull(node.config[SemanticsActions.GetTextLayoutResult].action)(layout))
                val text = layout.single()
                assertEquals(1, text.lineCount, "sur $step")
                assertTrue(text.multiParagraph.maxIntrinsicWidth <= text.size.width, "sur $step : ${text.size}")
                rows += names.map { onNode(hasText(it)).getUnclippedBoundsInRoot().top }.toSet().size
            }
            assertTrue(rows.containsAll(setOf(1, 2)), "la limite n'a pas été franchie : $rows")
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
        /** La place de la barre sur un téléphone de 360 dp. */
        const val WIDTH = 328
        const val FLARE = 0.05f
        const val READABLE = 4.5f
    }
}
