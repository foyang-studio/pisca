package tech.foyang.pisca.feature.settings

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.feature.settings.welcome.WelcomeActions
import tech.foyang.pisca.feature.settings.welcome.WelcomeContent
import tech.foyang.pisca.feature.settings.welcome.WelcomeMoves
import tech.foyang.pisca.feature.settings.welcome.WelcomeStep
import tech.foyang.pisca.feature.settings.welcome.welcomePreviewState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Quand la question défile, la flèche reste : on revient en arrière sans remonter tout l'écran. */
@OptIn(ExperimentalTestApi::class)
class WelcomeBackTest {
    /** Un texte très grossi, puis un téléphone couché : 300 dp, sous ce qu'il faut pour un en-tête fixe. */
    @Test
    fun `tout en bas de la description d'un bac, la fleche repond`() {
        for ((height, mode) in listOf(780 to ScreenPreviewMode.Largest, 300 to ScreenPreviewMode.Light)) {
            runDesktopComposeUiTest(width = 360, height = height) {
                var backs = 0
                val moves =
                    object : WelcomeMoves {
                        override fun back() {
                            backs++
                        }
                    }
                setContent {
                    ScreenPreviewFrame(mode) {
                        WelcomeContent(welcomePreviewState.copy(step = WelcomeStep.Tank), object : WelcomeActions {}, moves)
                    }
                }
                val question = hasScrollAction() and hasAnyDescendant(title)
                onNode(question).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(0f, FAR)) }
                waitForIdle()
                onNode(title).assertIsNotDisplayed()
                onNodeWithContentDescription("Retour").performClick()
                assertEquals(1, backs, "$height, $mode")
            }
        }
    }

    private val title = isHeading() and hasText("bac", substring = true)

    private companion object {
        const val FAR = 100_000f
    }
}
