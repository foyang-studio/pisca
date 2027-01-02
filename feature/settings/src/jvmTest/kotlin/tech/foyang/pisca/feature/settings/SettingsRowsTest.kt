package tech.foyang.pisca.feature.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SettingsRowsTest {
    private val opened = mutableListOf<Route>()
    private var contextual = 0

    private fun settings(check: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent {
                ScreenPreviewFrame(ScreenPreviewMode.Light) {
                    SettingsScreen(onOpen = { opened += it }, onSearch = {}, onHelp = { contextual++ })
                }
            }
            check()
        }

    @Test
    fun `chaque rangee ouvre sa rubrique, et « Toute l'aide » le sommaire`() =
        settings {
            for (row in listOf("Nom, pays", "Thème, couleurs", "Toute l’aide")) onNodeWithText(row, substring = true).performClick()
            assertEquals(listOf(Route.FarmSettings(), Route.Appearance(), Route.Help), opened)
            assertEquals(0, contextual)
        }

    @Test
    fun `le point d'interrogation demande l'aide de cet ecran, pas le sommaire`() =
        settings {
            onNodeWithContentDescription("Aide sur cet écran").performClick()
            assertEquals(1, contextual)
            assertEquals(emptyList(), opened)
        }
}
