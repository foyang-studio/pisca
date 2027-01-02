package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.testing.touchTargetProblems
import tech.foyang.pisca.feature.bacs.feeding.FeedingAdvicePreview
import tech.foyang.pisca.feature.bacs.feeding.FeedingAskPreview
import tech.foyang.pisca.feature.bacs.feeding.FeedingCalculatedPreview
import tech.foyang.pisca.feature.bacs.feeding.FeedingProposedPreview
import tech.foyang.pisca.feature.bacs.feeding.FeedingQuantitiesPreview
import kotlin.test.Test
import kotlin.test.assertEquals

/** Q10 : chaque cible des écrans fait 48 dp au moins et n'empiète pas sur sa voisine, à 100 % comme à 200 %. */
@OptIn(ExperimentalTestApi::class)
class TouchTargetTest {
    @Test
    fun `les cibles des ecrans se touchent sans se gener`() {
        check("la liste") { TanksPreview(it) }
        check("aucun bac") { NoTankPreview(it) }
        check("la fiche") { TankDetailPreview(it) }
        check("un bac sans lot") { EmptyTankPreview(it) }
        check("la méthode") { FeedingProposedPreview(it) }
        check("mes quantités") { FeedingQuantitiesPreview(it) }
        check("la ration calculée") { FeedingCalculatedPreview(it) }
        check("je ne sais pas") { FeedingAskPreview(it) }
        check("la proposition") { FeedingAdvicePreview(it) }
    }

    private fun check(
        name: String,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Largest).forEach { mode ->
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent { content(mode) }
            assertEquals(emptyList(), touchTargetProblems(PiscaLayout.touchTargetMin), "$name, $mode")
        }
    }
}
