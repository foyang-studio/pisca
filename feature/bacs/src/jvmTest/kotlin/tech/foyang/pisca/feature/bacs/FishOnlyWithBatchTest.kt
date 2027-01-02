package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.tank.TankOverview
import kotlin.test.Test
import kotlin.test.assertTrue

/** ADR-016 : pas de silure dans un bac sans lot. Un lot dont le nombre est inconnu garde les siens : il y en a. */
@OptIn(ExperimentalTestApi::class)
class FishOnlyWithBatchTest {
    private val empty = emptyTanks(1).single()
    private val unknown = empty.copy(current = current(empty.tank.id, StockReading.Unknown(null)))

    @Test
    fun `dans la liste, les silures viennent avec le lot`() =
        fishOnlyIn({ TanksContent(TanksUiState.Ready(listOf(it))) }) { 0 until top(empty.tank.name) }

    @Test
    fun `sur la fiche, les silures viennent avec le lot`() =
        fishOnlyIn({ TankDetailContent(TankDetailUiState.Ready(it.sheet())) }) {
            val volume =
                onNodeWithText("L d’eau", substring = true)
                    .fetchSemanticsNode()
                    .boundsInRoot.bottom
                    .toInt()
            volume until volume + PICTURE
        }

    private fun fishOnlyIn(
        screen: @Composable (TankOverview) -> Unit,
        rows: ComposeUiTest.() -> IntRange,
    ) {
        val water = picture({ screen(empty) }, rows)
        val inhabited = picture({ screen(unknown) }, rows)
        val fish = water.zip(inhabited).count { (before, after) -> after < before - DARKER }
        assertTrue(fish > FISH, "$fish points plus sombres avec un lot")
    }

    private fun ComposeUiTest.top(text: String): Int =
        onNodeWithText(text, useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot.top
            .toInt()

    /** La clarté de chaque point des lignes [rows] : celles du dessin, sans les mots du lot. */
    private fun picture(
        screen: @Composable () -> Unit,
        rows: ComposeUiTest.() -> IntRange,
    ): List<Float> {
        var points = emptyList<Float>()
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light, content = screen) }
            val range = rows()
            val map = onRoot().captureToImage().toPixelMap()
            points = range.flatMap { y -> (0 until map.width).map { x -> map[x, y].luminance() } }
        }
        return points
    }

    private companion object {
        const val PICTURE = 120
        const val DARKER = 0.1f
        const val FISH = 100
    }
}
