package tech.foyang.pisca.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Le dernier recours de composants.md §1 : à 200 % linéaire, dans un cadre de 400 dp, « 194 000 F » en
 * `moneyHero` ne tient pas sur une ligne. La coupure tombe entre deux groupes de chiffres, jamais dans un
 * groupe (le défaut vu sur l'image de la CI : « 19400 » puis « 0 F »).
 */
@OptIn(ExperimentalTestApi::class)
class MoneyFigureBreakTest {
    private val amount = "194\u202F000 F"
    private val long = "\u221212\u202F345\u202F678\u202F900 F"

    @Test
    fun `le montant trop large se coupe entre deux groupes, jamais dans un groupe`() {
        listOf(amount, long).forEach { text ->
            val lines = linesAt200(groupBreakable(text))
            assertTrue(lines.size > 1, "le cas doit passer à la ligne pour éprouver la règle : $lines")
            lines.forEach { line -> assertTrue(line.isWholeGroups(), "coupure dans un groupe : $lines") }
            assertTrue(lines.first().startsWith(if (text == long) "\u221212" else "194"), "le signe quitte le premier groupe : $lines")
        }
    }

    @Test
    fun `sans la variante coupable, le nombre se couperait dans un groupe`() {
        val lines = linesAt200(long)
        assertTrue(lines.any { !it.isWholeGroups() }, "la garde ne mordrait sur rien : $lines")
    }

    @Test
    fun `le composant passe à la ligne au double de la police, sans rapetisser ni déborder`() {
        val spoken = "cent quatre-vingt-quatorze mille francs CFA"
        var line = 0
        runDesktopComposeUiTest(width = FRAME.value.toInt(), height = FRAME.value.toInt() * 2) {
            setContent {
                PiscaTheme {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                        val style = PiscaTheme.numeric.moneyHero
                        line = rememberTextMeasurer().measure("194", style).size.height
                        Box(Modifier.width(FRAME - PiscaSpacing.space4 * 2)) {
                            MoneyFigure(amount, spoken, style = MoneyStyle.Hero)
                        }
                    }
                }
            }
            val size = onNodeWithContentDescription(spoken).fetchSemanticsNode().size
            assertTrue(size.width <= (FRAME - PiscaSpacing.space4 * 2).value.toInt(), "le montant déborde : $size")
            // Plus d'une ligne et demie au corps entier : deux lignes, ni rapetissées ni rognées à une seule.
            assertTrue(size.height * 2 > 3 * line, "le montant tient sur une ligne, donc rapetissé ou rogné : $size, ligne $line")
        }
    }

    @Test
    fun `la variante ne touche ni le signe ni la devise`() {
        assertEquals("\u221212\u202F\u200B345 F", groupBreakable("\u221212\u202F345 F"))
        assertEquals("450 F", groupBreakable("450 F"))
    }

    /** Les lignes du texte en `moneyHero`, à 200 % linéaire, dans le cadre de 400 dp (marges retirées), avec leurs bornes dans [text]. */
    private fun linesAt200(text: String): List<Line> {
        var layout: TextLayoutResult? = null
        runDesktopComposeUiTest {
            setContent {
                PiscaTheme {
                    CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                        val style = PiscaTheme.numeric.moneyHero
                        layout =
                            rememberTextMeasurer().measure(
                                text,
                                style,
                                constraints =
                                    Constraints(
                                        maxWidth =
                                            (
                                                FRAME -
                                                    PiscaSpacing.space4 * 2
                                            ).value.toInt(),
                                    ),
                            )
                    }
                }
            }
            waitForIdle()
        }
        val result = checkNotNull(layout)
        return (0 until result.lineCount).map { Line(text, result.getLineStart(it), result.getLineEnd(it)) }
    }

    private class Line(
        val text: String,
        val start: Int,
        val end: Int,
    ) {
        /** Aucune coupure entre deux chiffres, à l'un ou l'autre bout de la ligne. */
        fun isWholeGroups(): Boolean = !splitsDigits(start) && !splitsDigits(end)

        fun startsWith(prefix: String): Boolean = text.substring(start).startsWith(prefix)

        private fun splitsDigits(at: Int): Boolean = at in 1 until text.length && text[at - 1].isDigit() && text[at].isDigit()

        override fun toString(): String = text.substring(start, end).filterNot { it == '\u200B' }
    }

    private companion object {
        /** La largeur des tests d'image (ComponentScreenshotTest.WIDTH). */
        val FRAME = 400.dp
    }
}
