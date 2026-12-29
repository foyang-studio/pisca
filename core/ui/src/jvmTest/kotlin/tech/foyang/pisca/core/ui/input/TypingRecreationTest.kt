package tech.foyang.pisca.core.ui.input

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Une recréation (rotation, thème) garde ce qui est tapé, sauf si l'app dit autre chose entre-temps. */
@OptIn(ExperimentalTestApi::class)
class TypingRecreationTest {
    /** Le texte du champ après une recréation, quand l'app vaut alors [value]. */
    private fun recreated(value: Int): String {
        var app by mutableStateOf(0)
        var shown by mutableStateOf(true)
        var registry by mutableStateOf(SaveableStateRegistry(null) { true })
        lateinit var typing: Typing<Int>
        runDesktopComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    if (shown) typing = rememberTyping(app, read = { it.toIntOrNull() ?: 0 }, write = { "$it" })
                }
            }
            runOnIdle {
                typing.type("08", 8)
                app = 8
            }
            val saved = runOnIdle { registry.performSave() }
            runOnIdle { shown = false }
            runOnIdle {
                registry = SaveableStateRegistry(saved) { true }
                app = value
                shown = true
            }
            waitForIdle()
        }
        return typing.text
    }

    @Test
    fun `le texte tape revient tel quel`() = assertEquals("08", recreated(8))

    @Test
    fun `un texte perime laisse la place a la valeur de l'app`() = assertEquals("120", recreated(120))
}
