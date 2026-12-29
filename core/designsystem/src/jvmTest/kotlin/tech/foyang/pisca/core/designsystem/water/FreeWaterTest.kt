package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Les silures de l'en-tête ne traversent aucun texte ni aucune icône, quelle que soit la taille du texte (ADR-016). */
@OptIn(ExperimentalTestApi::class)
class FreeWaterTest {
    private val texts = listOf("Aujourd'hui", "Audrey Aqua Fish", "2 bacs, 1 503 L d'eau")

    /** La mise en page seule, aux tailles de l'app. À partir de 150 %, l'en-tête ne dessine plus de silure, même s'il a la place. */
    @Test
    fun `l'eau libre ne touche ni les textes ni les icones, et garde deux silures`() {
        for (scale in TextScaleTokens.steps) {
            header(scale, { Lines() }) { zones, taken ->
                assertEquals(texts.size + 2, taken.size)
                for (zone in zones) for (box in taken) assertTrue(!zone.overlaps(box), "$scale : $zone traverse $box")
                assertEquals(2, zones.size, "$scale : $zones")
            }
        }
    }

    @Test
    fun `une ligne qui prend toute la largeur ne laisse d'eau libre qu'entre les icones`() =
        header(TextScaleTokens.DEFAULT, { Text(texts.first(), Modifier.fillMaxWidth()) }) { zones, _ ->
            assertEquals(1, zones.size, "$zones")
        }

    @Test
    fun `a silure egal, la place la plus haute est choisie`() {
        val rows = listOf(Rect(0f, 48f, 180f, 88f), Rect(0f, 88f, 180f, 140f))
        assertEquals(listOf(Rect(180f, 48f, 352f, 140f)), Density(1f).freeWater(null, rows, Rect(0f, 0f, 352f, 140f)))
    }

    /** Mesuré sur l'image, à chaque instant du tour : moustaches et queue comprises. */
    @Test
    fun `un silure ne sort jamais de son eau libre`() =
        runDesktopComposeUiTest {
            for (zone in waters) {
                for (step in 0 until STEPS) {
                    // Un pixel de marge : le bord d'un tracé est adouci.
                    val room = zone.inflate(1f)
                    val out = drawn(zone, step.toFloat() / STEPS).filterNot { (x, y) -> room.contains(Offset(x.toFloat(), y.toFloat())) }
                    assertTrue(out.isEmpty(), "$zone, tour $step/$STEPS : ${out.take(3)}")
                }
            }
        }

    private fun drawn(
        zone: Rect,
        turn: Float,
    ): List<Pair<Int, Int>> {
        val size = Size(260f, 180f)
        val image = ImageBitmap(size.width.toInt(), size.height.toInt())
        val density = Density(1f)
        val length = density.fishLength(zone)
        assertTrue(length > 0f, "aucun silure dans $zone")
        CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), size) {
            for (place in SideSilure.Place.entries) {
                with(SideSilure()) { swim(place, turn, zone, SideSilure.Look(length, Color.Black, Color.Black), height = 0.5f) }
            }
        }
        val map = image.toPixelMap()
        return (0 until map.height).flatMap { y -> (0 until map.width).filter { map[it, y].alpha > 0f }.map { it to y } }
    }

    private fun header(
        scale: Float,
        content: @Composable () -> Unit,
        check: (List<Rect>, List<Rect>) -> Unit,
    ) = runDesktopComposeUiTest(width = 360, height = 400) {
        val free = FreeWater()
        setContent {
            ConfiguredPiscaTheme(PiscaPalette.Default, PiscaTypePairing.Default, false, scale, true, null) {
                HeaderLayout(free, Modifier.fillMaxWidth(), { Icon("retour") }, { Icon("aide") }, content)
            }
        }
        val marks = texts.map { hasText(it) } + ICONS.map { hasTestTag(it) }
        val written = SemanticsMatcher("texte ou icône") { node -> marks.any { it.matches(node) } }
        val taken = onAllNodes(written).fetchSemanticsNodes().map { it.boundsInRoot }
        check(free.zones, taken)
    }

    @Composable
    private fun Icon(tag: String) = Spacer(Modifier.testTag(tag).size(48.dp))

    @Composable
    private fun Lines() {
        Text(texts[0], Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.headlineMedium)
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            Text(texts[1], style = MaterialTheme.typography.titleLarge)
            Text(texts[2], style = MaterialTheme.typography.bodyLarge)
        }
    }

    private companion object {
        /** La dernière est large et basse : là, c'est la hauteur qui limite le silure. */
        val waters = listOf(Rect(60f, 40f, 230f, 140f), Rect(20f, 30f, 230f, 78f), Rect(100f, 60f, 190f, 90f), Rect(10f, 60f, 250f, 85f))
        const val STEPS = 40
        val ICONS = listOf("retour", "aide")
    }
}
