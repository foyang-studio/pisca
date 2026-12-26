package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.feature.settings.appearance.AppearanceHighlightPreview
import tech.foyang.pisca.feature.settings.appearance.AppearancePreview
import tech.foyang.pisca.feature.settings.farm.FarmCountryChangePreview
import tech.foyang.pisca.feature.settings.farm.FarmSettingsPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomePreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeProblemsPreview
import kotlin.test.Test

/** R9 : chaque écran de la feature, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun welcome() = captureAll("welcome", 1600) { WelcomePreview(it) }

    @Test
    fun welcomeProblems() = captureAll("welcome_problems", 1600) { WelcomeProblemsPreview(it) }

    @Test
    fun appearance() = captureAll("appearance", 1800) { AppearancePreview(it) }

    @Test
    fun appearanceHighlight() = captureAll("appearance_highlight", 1800) { AppearanceHighlightPreview(it) }

    @Test
    fun settings() = captureAll("settings", 780) { SettingsPreview(it) }

    @Test
    fun farm() = captureAll("farm", 1800) { FarmSettingsPreview(it) }

    @Test
    fun farmCountryChange() = captureAll("farm_country_change", 1300) { FarmCountryChangePreview(it) }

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
