package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import kotlin.test.Test
import kotlin.test.assertTrue

/** La barre flotte sur le bas de Ma ferme : défilé à fond, la dernière ligne s'arrête au-dessus d'elle (ADR-017). */
@OptIn(ExperimentalTestApi::class)
class UnderBarTest {
    @Test
    fun `le bout de Ma ferme ne reste jamais sous la barre`() {
        for (mode in ScreenPreviewMode.entries) {
            runDesktopComposeUiTest(width = 360, height = HEIGHT) {
                setContent {
                    ScreenPreviewFrame(mode) {
                        SettingsContent(previewState, {}, {}, onSearch = {}, onHelp = {}, contentPadding = PaddingValues(bottom = BAR.dp))
                    }
                }
                val last = onNode(hasText(HELP))
                last.performScrollTo()
                onRoot().performTouchInput { repeat(3) { swipeUp() } }
                val bottom = last.getUnclippedBoundsInRoot().bottom
                assertTrue(bottom <= (HEIGHT - BAR).dp, "$mode : $bottom")
            }
        }
    }

    private companion object {
        const val BAR = 96

        /** Assez bas pour que la liste défile, même à la taille normale du texte. */
        const val HEIGHT = 380
        const val HELP = "Comment faire, rangé par tâche."
    }
}
