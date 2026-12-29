package tech.foyang.pisca.feature.today

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test

/** Un nom sans ses bacs se lirait comme une ferme vide : rien ne s'affiche avant que tout soit lu. */
@OptIn(ExperimentalTestApi::class)
class UnreadFarmTest {
    @Test
    fun `avant la lecture, ni nom ni bacs ni phrase, seulement le titre`() =
        runDesktopComposeUiTest {
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(TodayUiState(farmName = FARM)) } }
            onNode(hasText("Aujourd’hui")).assertExists()
            onNode(hasText(FARM)).assertDoesNotExist()
            onNode(hasText("bacs", substring = true, ignoreCase = true)).assertDoesNotExist()
        }

    private companion object {
        const val FARM = "Ferme du puits"
    }
}
