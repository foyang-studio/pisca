package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.testing.touchTargetProblems
import tech.foyang.pisca.feature.settings.appearance.AppearancePreview
import tech.foyang.pisca.feature.settings.farm.FarmCountryChangePreview
import tech.foyang.pisca.feature.settings.farm.FarmSettingsPreview
import tech.foyang.pisca.feature.settings.welcome.WelcomePreview
import kotlin.test.Test
import kotlin.test.assertEquals

/** Q10 : chaque cible des écrans fait 48 dp au moins et n'empiète pas sur sa voisine, à 100 % comme à 200 %. */
@OptIn(ExperimentalTestApi::class)
class TouchTargetTest {
    @Test
    fun `les cibles des ecrans se touchent sans se gener`() {
        check("Accueil", 1600) { WelcomePreview(it) }
        check("Apparence", 1800) { AppearancePreview(it) }
        check("Paramètres", 780) { SettingsPreview(it) }
        check("Ferme", 1800) { FarmSettingsPreview(it) }
        check("Changement de pays", 1300) { FarmCountryChangePreview(it) }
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
