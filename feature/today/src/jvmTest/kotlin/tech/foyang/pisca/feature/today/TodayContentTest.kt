package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Aujourd'hui ne dit que ce qui est enregistré (R8), et rien tant que rien n'est lu. */
@OptIn(ExperimentalTestApi::class)
class TodayContentTest {
    private val farm = FarmId.new()

    private fun tank(
        name: String,
        liters: Long,
    ) = Tank(TankId.new(), farm, name, TankType.Tarp, TankShape.Known(liters), liters, FeedingMode.Satiety)

    private fun shows(
        state: TodayUiState,
        vararg expected: Pair<String, Int>,
    ) = runDesktopComposeUiTest(width = 360, height = 780) {
        setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(state) } }
        for ((text, count) in expected) onAllNodes(hasText(text, substring = true)).assertCountEquals(count)
    }

    @Test
    fun `l'en-tete additionne l'eau de tous les bacs`() {
        val tanks = listOf(tank("A", 1_000), tank("B", 503), tank("C", 200))
        shows(TodayUiState(loaded = true, tanks = tanks), "3 bacs" to 1, "703 L" to 1, "503 L" to 1, "200 L" to 1)
    }

    @Test
    fun `un seul bac s'ecrit au singulier`() =
        shows(
            TodayUiState(loaded = true, tanks = listOf(tank("A", 503))),
            "1 bac," to 1,
            "bacs," to 0,
        )

    @Test
    fun `avant la lecture, aucun bac n'est annonce`() = shows(TodayUiState(), "0 bac" to 0, "Tes bacs" to 0)

    /** Le contenu fait la largeur de la fenêtre moins 32 dp de marges. */
    @Test
    fun `deux colonnes des 520 dp de contenu, une seule en dessous ou en tres gros texte`() {
        val state = TodayUiState(loaded = true, tanks = listOf(tank("A", 1_000)))
        for ((width, mode, beside) in listOf(
            Triple(551, ScreenPreviewMode.Light, false),
            Triple(552, ScreenPreviewMode.Light, true),
            Triple(900, ScreenPreviewMode.Largest, false),
        )) {
            runDesktopComposeUiTest(width = width, height = 780) {
                setContent { ScreenPreviewFrame(mode) { TodayContent(state) } }
                val tanks = onNode(hasText("Tes bacs")).getUnclippedBoundsInRoot()
                val next = onNode(hasText(NEXT, substring = true)).getUnclippedBoundsInRoot()
                assertEquals(beside, next.left > tanks.left, "$width, $mode")
                assertEquals(beside, next.top == tanks.top, "$width, $mode")
            }
        }
    }

    /** La barre flotte sur le bas de l'écran : défilé à fond, le dernier texte s'arrête au-dessus d'elle. */
    @Test
    fun `le bout de l'ecran ne reste jamais sous la barre`() {
        val tanks = ('A'..'F').map { tank("Bac $it", 503) }
        for (mode in ScreenPreviewMode.entries) {
            runDesktopComposeUiTest(width = 360, height = 780) {
                setContent {
                    ScreenPreviewFrame(mode) {
                        TodayContent(TodayUiState(loaded = true, tanks = tanks), contentPadding = PaddingValues(bottom = BAR.dp))
                    }
                }
                val last = onNode(hasText(NEXT, substring = true))
                last.performScrollTo()
                onRoot().performTouchInput { repeat(3) { swipeUp() } }
                val bottom = last.getUnclippedBoundsInRoot().bottom
                assertTrue(bottom <= (HEIGHT - BAR).dp, "$mode : $bottom")
            }
        }
    }

    /** À 200 %, un en-tête fixe prendrait l'écran entier : il défile alors avec les bacs. */
    @Test
    fun `l'en-tete reste en place, sauf quand le texte est tres grossi`() {
        val tanks = ('A'..'F').map { tank("Bac $it", 503) }
        for ((mode, stays) in listOf(ScreenPreviewMode.Light to true, ScreenPreviewMode.Largest to false)) {
            runDesktopComposeUiTest(width = 360, height = 780) {
                setContent { ScreenPreviewFrame(mode) { TodayContent(TodayUiState(loaded = true, tanks = tanks)) } }
                val title = onNode(isHeading() and hasText("Aujourd", substring = true))
                title.assertIsDisplayed()
                onNode(hasText("Bac F")).performScrollTo()
                if (stays) title.assertIsDisplayed() else title.assertIsNotDisplayed()
            }
        }
    }

    private companion object {
        const val BAR = 96
        const val HEIGHT = 780
        const val NEXT = "Les repas et les tâches"
    }
}
