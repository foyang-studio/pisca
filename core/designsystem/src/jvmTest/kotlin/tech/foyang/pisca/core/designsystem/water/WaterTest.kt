package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.color.PiscaSceneryColors
import tech.foyang.pisca.core.designsystem.color.resolveScenery
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import tech.foyang.pisca.core.designsystem.tokens.staticScenery
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** L'eau des écrans (ADR-016). Ce qui dessine passe par `runDesktopComposeUiTest`, qui installe le moteur graphique. */
@OptIn(ExperimentalTestApi::class)
class WaterTest {
    private val header = Size(360f, 220f)

    /** ENF-5 : mesuré sur l'image, rais et silures compris, à plusieurs instants. */
    @Test
    fun `le texte de l'en-tête reste lisible partout sur l'eau`() =
        runDesktopComposeUiTest {
            for (palette in PiscaPalette.entries) {
                for (dark in listOf(false, true)) {
                    // L'en-tête d'un titre seul, puis un grand : les silures passent sous le texte dans les deux.
                    for (size in listOf(Size(360f, 100f), header)) {
                        val scenery = resolveScenery(palette, dark, DynamicColorTokens.previewSeed)
                        val worst = TURNS.minOf { turn -> worstContrast(size, scenery, turn) }
                        assertTrue(worst >= TEXT, "$worst:1 ($palette, $size, sombre : $dark), attendu $TEXT:1")
                    }
                }
            }
        }

    @Test
    fun `l'eau s'arrête sur l'image dont elle est partie`() =
        runDesktopComposeUiTest {
            assertEquals(0, moved(0f, 1f), "l'image saute à la fin du tour")
            assertTrue(moved(0f, 0.3f) > 0, "l'eau est immobile")
        }

    @Test
    fun `réduites, les animations laissent l'eau immobile, sinon elle s'arrête après un tour`() {
        for ((reduced, end) in listOf(true to 0f, false to 1f)) {
            runDesktopComposeUiTest {
                lateinit var clock: WaterClock
                setContent { Themed(reduced) { clock = rememberWaterClock() } }
                waitForIdle()
                assertEquals(end, clock.turn, "animations réduites : $reduced")
            }
        }
    }

    /** ADR-016 : pas de silure dans un bac sans lot, et pourtant rien d'éteint, même sans reflets (forme inconnue). */
    @Test
    fun `une eau sans lot n'a aucun silure, et elle vit quand même`() =
        runDesktopComposeUiTest {
            val colors = staticScenery(PiscaPalette.Default, false).tank
            for (outline in listOf(TankOutline.Round(150, 100), TankOutline.Rectangular(400, 250, 100), TankOutline.Unknown)) {
                fun tank(
                    turn: Float,
                    life: Float,
                ) = render(header) {
                    with(TankDrawing(outline, TankMaterial.Tarp, colors, SideSilure(), size, this)) { draw(turn, life) }
                }
                for (turn in TURNS) assertEquals(0, tank(turn, life = 0f).count { it == colors.fish }, "$outline à $turn")
                assertTrue(tank(0f, life = 1f).count { it == colors.fish } > 0, "$outline : le lot n'a pas de silure")
                val start = tank(0f, life = 0f)
                assertTrue(start.zip(tank(0.3f, life = 0f)).any { (a, b) -> a != b }, "$outline : l'eau est éteinte")
                assertEquals(start, tank(1f, life = 0f), "$outline : l'image saute à la fin du tour")
            }
        }

    /** Un lot arrive : ses silures viennent en fondu, ou d'un coup si les animations sont réduites. */
    @Test
    fun `un lot qui arrive fait apparaître ses silures`() {
        for (reduced in listOf(true, false)) {
            runDesktopComposeUiTest {
                var stocked by mutableStateOf(false)
                mainClock.autoAdvance = false
                setContent {
                    Themed(reduced) {
                        DrawnTank(TankOutline.Round(150, 100), TankMaterial.Tarp, Modifier.testTag("bac").size(200.dp), stocked)
                    }
                }
                val fish = staticScenery(PiscaPalette.Default, false).tank.fish

                fun silures(): Boolean {
                    val map = onNodeWithTag("bac").captureToImage().toPixelMap()
                    return (0 until map.height).any { y -> (0 until map.width).any { x -> map[x, y] == fish } }
                }
                mainClock.advanceTimeBy(ARRIVAL)
                assertFalse(silures())
                stocked = true
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()
                assertEquals(reduced, silures(), "animations réduites : $reduced, aussitôt")
                mainClock.advanceTimeBy(ARRIVAL)
                assertTrue(silures(), "animations réduites : $reduced, à la fin")
            }
        }
    }

    /** Le nombre de silures est un décor : le dessin ne dit rien à TalkBack. */
    @Test
    fun `le bac dessiné ne s'annonce pas`() =
        runDesktopComposeUiTest {
            setContent {
                Themed(reduced = true) {
                    DrawnTank(TankOutline.Round(80, 100), TankMaterial.Tarp, Modifier.testTag("bac").size(200.dp))
                }
            }
            val spoken =
                SemanticsMatcher("dit quelque chose") {
                    SemanticsProperties.ContentDescription in it.config || SemanticsProperties.Text in it.config
                }
            onAllNodes(spoken).assertCountEquals(0)
        }

    @androidx.compose.runtime.Composable
    private fun Themed(
        reduced: Boolean,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) = ConfiguredPiscaTheme(
        palette = PiscaPalette.Default,
        typePairing = PiscaTypePairing.Default,
        darkTheme = false,
        textScale = TextScaleTokens.DEFAULT,
        reducedMotion = reduced,
        dynamicSeed = null,
        content = content,
    )

    private fun worstContrast(
        header: Size,
        scenery: PiscaSceneryColors,
        turn: Float,
    ): Float {
        val pixels =
            render(header) {
                with(WaterHeaderDrawing(scenery.header, SideSilure(), allOf(size), size, this)) { draw(turn) }
            }
        val text = scenery.header.content.luminance()
        // Le contenu s'arrête au-dessus de la vague.
        return pixels.take((header.width * (header.height - WaterHeader.wave.value)).toInt()).minOf { under ->
            (max(text, under.luminance()) + 0.05f) / (min(text, under.luminance()) + 0.05f)
        }
    }

    /** Plus sévère que l'écran : les silures passent ici partout, alors que l'en-tête les écarte des textes. */
    private fun allOf(size: Size) = List(2) { Rect(0f, 0f, size.width, size.height) }

    /** Les points qui changent franchement entre deux instants, en-tête et bac réunis. */
    private fun moved(
        from: Float,
        to: Float,
    ): Int {
        val scenery = staticScenery(PiscaPalette.Default, false)

        fun at(turn: Float) =
            render(header) {
                with(WaterHeaderDrawing(scenery.header, SideSilure(), allOf(size), size, this)) { draw(turn) }
                val tank = TankDrawing(TankOutline.Round(150, 100), TankMaterial.Cage, scenery.tank, SideSilure(), size, this)
                with(tank) { draw(turn) }
            }
        return at(from).zip(at(to)).count { (a, b) -> abs(a.luminance() - b.luminance()) > VISIBLE }
    }

    private fun render(
        size: Size,
        draw: DrawScope.() -> Unit,
    ): List<Color> {
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), size, draw)
        val map = image.toPixelMap()
        return (0 until map.height).flatMap { y -> (0 until map.width).map { x -> map[x, y] } }
    }

    private companion object {
        const val TEXT = 4.5f
        const val VISIBLE = 0.02f
        const val ARRIVAL = 2_000L
        val TURNS = listOf(0f, 0.13f, 0.25f, 0.4f, 0.5f, 0.75f, 0.9f)
    }
}
