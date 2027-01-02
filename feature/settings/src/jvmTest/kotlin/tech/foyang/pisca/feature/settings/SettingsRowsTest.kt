package tech.foyang.pisca.feature.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SettingsRowsTest {
    private val opened = mutableListOf<Route>()
    private val tanks = mutableListOf<TankId>()
    private var contextual = 0

    private fun settings(check: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent {
                ScreenPreviewFrame(ScreenPreviewMode.Light) {
                    SettingsContent(previewFarm, { opened += it }, { tanks += it }, onSearch = {}, onHelp = { contextual++ })
                }
            }
            check()
        }

    @Test
    fun `chaque rangee ouvre sa rubrique, et « Toute l'aide » le sommaire`() =
        settings {
            for (row in listOf("Nom, pays", "Thème, couleurs", "Toute l’aide")) {
                onNodeWithText(row, substring = true).performScrollTo().performClick()
            }
            assertEquals(listOf(Route.FarmSettings(), Route.Appearance(), Route.Help), opened)
            assertEquals(0, contextual)
        }

    /** 10 000 + 85 500 + 7 068 litres : 102,6 m³, au dixième. */
    @Test
    fun `la ferme se lit en tete, en trois chiffres vrais`() =
        settings {
            onNodeWithText("Ferme Mbouda").assertExists()
            for ((value, label) in listOf("3" to "bacs", "102,6 m³" to "d’eau", "2" to "lots en cours")) {
                onNode(hasText(value) and hasText(label)).assertExists("$value $label")
            }
        }

    @Test
    fun `un bac touche ouvre sa fiche`() =
        settings {
            onNode(hasText("Bac 1") and hasText("Jour 12")).performClick()
            val first = previewFarm.tanks.first().tank
            assertEquals(listOf(first.id), tanks)
            assertEquals(emptyList(), opened)
        }

    @Test
    fun `le point d'interrogation demande l'aide de cet ecran, pas le sommaire`() =
        settings {
            onNodeWithContentDescription("Aide sur cet écran").performClick()
            assertEquals(1, contextual)
            assertEquals(emptyList(), opened)
        }
}
