package tech.foyang.pisca.feature.help

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.testing.touchTargetProblems
import tech.foyang.pisca.feature.help.screen.HelpArticlePreview
import tech.foyang.pisca.feature.help.screen.HelpPreview
import tech.foyang.pisca.feature.help.search.SearchEmptyPreview
import tech.foyang.pisca.feature.help.search.SearchNothingPreview
import tech.foyang.pisca.feature.help.search.SearchResultsPreview
import kotlin.test.Test
import kotlin.test.assertEquals

/** Q10 : chaque cible des écrans fait 48 dp au moins et n'empiète pas sur sa voisine, à 100 % comme à 200 %. */
@OptIn(ExperimentalTestApi::class)
class TouchTargetTest {
    @Test
    fun `les cibles des ecrans se touchent sans se gener`() {
        check("Aide", 1200) { HelpPreview(it) }
        check("Article", 1600) { HelpArticlePreview(it) }
        check("Recherche vide", 780) { SearchEmptyPreview(it) }
        check("Résultats", 780) { SearchResultsPreview(it) }
        check("Rien trouvé", 780) { SearchNothingPreview(it) }
    }

    private fun check(
        name: String,
        height: Int,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Largest).forEach { mode ->
        runDesktopComposeUiTest(width = WIDTH, height = height) {
            setContent { content(mode) }
            assertEquals(emptyList(), touchTargetProblems(PiscaLayout.touchTargetMin), "$name, $mode")
        }
    }

    private companion object {
        const val WIDTH = 360
    }
}
