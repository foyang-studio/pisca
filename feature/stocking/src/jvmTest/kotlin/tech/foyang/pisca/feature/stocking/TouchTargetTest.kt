package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.testing.touchTargetProblems
import kotlin.test.Test
import kotlin.test.assertEquals

/** Q10 : chaque cible fait 48 dp au moins et n'empiète pas sur sa voisine, à 100 % comme à 200 %. */
@OptIn(ExperimentalTestApi::class)
class TouchTargetTest {
    @Test
    fun `les cibles se touchent sans se gener`() {
        check("Reprise", 1500) { StockingBlankPreview(it) }
        check("Lot neuf", 1700) { StockingNewPreview(it) }
        check("Tout déplié", 4400) { StockingProblemsPreview(it) }
        check("Bac occupé", 640) { StockingOccupiedPreview(it) }
    }

    private fun check(
        name: String,
        height: Int,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Largest).forEach { mode ->
        runDesktopComposeUiTest(width = 360, height = height) {
            setContent { content(mode) }
            assertEquals(emptyList(), touchTargetProblems(PiscaLayout.touchTargetMin), "$name, $mode")
        }
    }
}
