package tech.foyang.pisca.feature.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SettingsRowsTest {
    @Test
    fun `chaque rangee ouvre sa rubrique, et l'aide n'a qu'une entree`() {
        val opened = mutableListOf<Route>()
        runDesktopComposeUiTest(width = 360, height = 780) {
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { SettingsScreen(onOpen = { opened += it }, onSearch = {}) } }
            for (row in listOf("Nom, pays", "Thème, couleurs", "Comment faire")) onNode(hasText(row, substring = true)).performClick()
            assertEquals(listOf(Route.FarmSettings(), Route.Appearance(), Route.Help), opened)
            val help = hasText("Aide", substring = true) or hasContentDescription("Aide", substring = true)
            onAllNodes(hasClickAction() and help).assertCountEquals(1)
        }
    }
}
