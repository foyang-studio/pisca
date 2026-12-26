package tech.foyang.pisca.core.ui.weight

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import kotlin.test.Test

/** Ce que TalkBack lit d'un poids, avec les textes des ressources : le signe se dit « moins ». */
@OptIn(ExperimentalTestApi::class)
class WeightTextTest {
    private fun spokenOf(grams: Long) =
        runDesktopComposeUiTest {
            var spoken = ""
            setContent {
                PiscaTheme {
                    spoken = spokenWeight(grams)
                    BasicText("poids", Modifier.semantics { contentDescription = spoken })
                }
            }
            onNodeWithContentDescription(spoken).assertExists()
            expected[grams]?.let { onNodeWithContentDescription(it).assertExists() }
        }

    private val expected =
        mapOf(
            -12L to "moins 12 grammes",
            -1_500L to "moins 1,5 kilogramme",
            1_996L to "2 kilogrammes",
        )

    @Test
    fun `un écart sous le kilo se lit « moins 12 grammes »`() = spokenOf(-12)

    @Test
    fun `un écart au-dessus du kilo se lit « moins 1,5 kilogramme »`() = spokenOf(-1_500)

    @Test
    fun `1 996 g se lit « 2 kilogrammes »`() = spokenOf(1_996)
}
