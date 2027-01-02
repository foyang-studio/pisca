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
import tech.foyang.pisca.feature.settings.welcome.WelcomeCyclePreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeFarmPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeReadyPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeReadyProblemsPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeSpeciesPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeTankKeyboardPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeTankPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomeTankProblemPreview
import kotlin.test.Test

/** R9 : chaque écran de la feature, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun welcome() = captureAll("welcome", 780) { WelcomeFarmPreview(it) }

    @Test
    fun welcomeCycle() = captureAll("welcome_cycle", 780) { WelcomeCyclePreview(it) }

    @Test
    fun welcomeSpecies() = captureAll("welcome_species", 780) { WelcomeSpeciesPreview(it) }

    @Test
    fun welcomeTank() = captureAll("welcome_tank", 780) { WelcomeTankPreview(it) }

    @Test
    fun welcomeTankProblem() = captureAll("welcome_tank_problem", 780) { WelcomeTankProblemPreview(it) }

    @Test
    fun welcomeTankKeyboard() = captureAll("welcome_tank_keyboard", 400) { WelcomeTankKeyboardPreview(it) }

    @Test
    fun welcomeReady() = captureAll("welcome_ready", 780) { WelcomeReadyPreview(it) }

    @Test
    fun welcomeReadyProblems() = captureAll("welcome_ready_problems", 780) { WelcomeReadyProblemsPreview(it) }

    @Test
    fun appearance() = captureAll("appearance", 1800) { AppearancePreview(it) }

    @Test
    fun appearanceHighlight() = captureAll("appearance_highlight", 1800) { AppearanceHighlightPreview(it) }

    @Test
    fun settings() = captureAll("settings", 780) { SettingsPreview(it) }

    @Test
    fun settingsOneTank() = captureAll("settings_one_tank", 780) { SettingsOneTankPreview(it) }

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
