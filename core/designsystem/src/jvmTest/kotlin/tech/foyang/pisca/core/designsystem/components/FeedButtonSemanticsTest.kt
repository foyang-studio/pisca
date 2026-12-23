package tech.foyang.pisca.core.designsystem.components

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import kotlin.test.Test

/**
 * Les boutons du repas pour un lecteur d'écran (composants.md §3, ENF-5.3) : chacun est un bouton, avec son
 * action, et dit quand il est désactivé.
 */
@OptIn(ExperimentalTestApi::class)
class FeedButtonSemanticsTest {
    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    private val hasLongClick = SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick)

    @Test
    fun `chaque état du bouton Nourri est un bouton avec ses deux actions`() {
        FeedState.entries.filter { it != FeedState.Done && it != FeedState.Disabled }.forEach { state ->
            runDesktopComposeUiTest {
                setContent {
                    PiscaTheme {
                        FeedButton(state, "Nourri", SPOKEN, onFeed = {}, onFeedOtherwise = {})
                    }
                }
                onNodeWithContentDescription(SPOKEN)
                    .assertHasClickAction()
                    .assert(isButton)
                    .assert(hasLongClick)
                    .assertIsEnabled()
            }
        }
    }

    @Test
    fun `les boutons moins et plus d'À satiété sont des boutons, moins se dit désactivé`() =
        runDesktopComposeUiTest {
            setContent {
                PiscaTheme {
                    SatietyFeedControl(
                        feedButton = {},
                        referenceText = "référence : 2,1 kg",
                        lessSpoken = LESS,
                        moreSpoken = MORE,
                        onLess = {},
                        onMore = {},
                        lessEnabled = false,
                    )
                }
            }
            onNodeWithContentDescription(LESS).assertHasClickAction().assert(isButton).assertIsNotEnabled()
            onNodeWithContentDescription(MORE).assertHasClickAction().assert(isButton).assertIsEnabled()
        }

    private companion object {
        const val SPOKEN = "Nourri, bac A, 2,1 kilos, repas de 7 heures"
        const val LESS = "une demi-boîte de moins"
        const val MORE = "une demi-boîte de plus"
    }
}
