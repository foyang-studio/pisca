package tech.foyang.pisca.feature.help

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.feature.help.search.SearchContent
import tech.foyang.pisca.feature.help.search.SearchUiState
import kotlin.test.Test
import kotlin.test.assertEquals

/** La recherche sur un téléphone lent : la question revient en retard, la frappe n'y perd rien. */
@OptIn(ExperimentalTestApi::class)
class LateQueryTest {
    @Test
    fun `chaque lettre tapee reste, et la derniere question est la bonne`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            var state by mutableStateOf(SearchUiState())
            setContent {
                val scope = rememberCoroutineScope()
                ScreenPreviewFrame(ScreenPreviewMode.Light) {
                    SearchContent(
                        state,
                        onQueryChange = {
                            scope.launch {
                                delay(LATE)
                                state = state.copy(query = it)
                            }
                        },
                        onOpen = {},
                        onBack = {},
                        onHelp = {},
                    )
                }
            }
            val field = onNode(hasSetTextAction())
            QUERY.forEach {
                field.performTextInput(it.toString())
                mainClock.advanceTimeBy(KEY)
            }
            mainClock.advanceTimeBy(LATE * 2)
            waitForIdle()
            field.assertTextContains(QUERY)
            assertEquals(QUERY, state.query)
        }

    private companion object {
        const val QUERY = "couleurs"
        const val LATE = 300L
        const val KEY = 48L
    }
}
