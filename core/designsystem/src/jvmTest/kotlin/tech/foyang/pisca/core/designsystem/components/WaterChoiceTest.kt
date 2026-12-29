package tech.foyang.pisca.core.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test
import kotlin.test.assertEquals

/** Le choix des couleurs (composants.md §8) : cinq boutons radio, dont un qui dit pourquoi il ne répond pas. */
@OptIn(ExperimentalTestApi::class)
class WaterChoiceTest {
    private val chosen = mutableListOf<PiscaPalette>()

    private fun group(
        seed: Color?,
        check: androidx.compose.ui.test.ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 400, height = 640) {
        setContent {
            PiscaTheme {
                WaterChoiceGroup(
                    selected = PiscaPalette.Basalte,
                    onSelect = { chosen += it },
                    label = { it.name },
                    dynamicSeed = seed,
                    unavailableNote = NOTE,
                    unavailableState = STATE,
                    invariantsNote = "",
                    onUnavailable = {},
                )
            }
        }
        check()
    }

    @Test
    fun `chaque palette se choisit d'un appui, et la palette choisie est annoncee`() =
        group(DynamicColorTokens.previewSeed) {
            onAllNodes(isSelectable()).assertCountEquals(PiscaPalette.entries.size)
            onNode(hasText(PiscaPalette.Basalte.name)).assertIsSelected()
            for (palette in PiscaPalette.entries) onNode(hasText(palette.name)).assertIsEnabled().performClick()
            assertEquals(PiscaPalette.entries.toList(), chosen)
            onAllNodes(hasText(NOTE)).assertCountEquals(0)
        }

    @Test
    fun `sans fond d'ecran a lire, la Dynamique dit pourquoi et ne change rien`() =
        group(seed = null) {
            onNode(hasText(PiscaPalette.Dynamic.name) and hasStateDescription(STATE)).assertIsNotEnabled().performClick()
            assertEquals(emptyList(), chosen)
            onAllNodes(hasText(NOTE)).assertCountEquals(1)
        }

    private companion object {
        const val NOTE = "note"
        const val STATE = "disponible sur Android 12 et plus"
    }
}
