package tech.foyang.pisca.feature.help

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.ui.start.NewerDataScreen
import tech.foyang.pisca.feature.help.screen.HelpArticlePreview
import tech.foyang.pisca.feature.help.screen.HelpPreview
import tech.foyang.pisca.feature.help.search.SearchEmptyPreview
import tech.foyang.pisca.feature.help.search.SearchNothingPreview
import tech.foyang.pisca.feature.help.search.SearchResultsPreview
import kotlin.test.Test

/** R9 : chaque écran de la feature, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun help() = captureAll("help", 1200) { HelpPreview(it) }

    @Test
    fun helpArticle() = captureAll("help_article", 1600) { HelpArticlePreview(it) }

    @Test
    fun searchEmpty() = captureAll("search_empty", 780) { SearchEmptyPreview(it) }

    @Test
    fun searchResults() = captureAll("search_results", 780) { SearchResultsPreview(it) }

    @Test
    fun searchNothing() = captureAll("search_nothing", 780) { SearchNothingPreview(it) }

    /** L'écran vit dans core:ui, son article ici. */
    @Test
    fun newerData() = captureAll("newer_data", 780) { ScreenPreviewFrame(it) { NewerDataScreen() } }

    private fun captureAll(
        name: String,
        height: Int,
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = ScreenPreviewMode.entries.forEach { mode ->
        runDesktopComposeUiTest(width = WIDTH, height = height) {
            setContent { content(mode) }
            onRoot().captureRoboImage("src/jvmTest/snapshots/screens/${name}_${mode.name.lowercase()}.png")
        }
    }

    private companion object {
        const val WIDTH = 360
    }
}
