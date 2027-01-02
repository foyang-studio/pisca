package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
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
import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.TankDay
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.ui.screen.LocalSideInset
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

    private fun dayOf(tanks: List<Tank>) =
        FarmDay(
            Farm(farm, null, "CM", "Africa/Douala"),
            LocalDateTime(2026, 12, 30, 7, 5),
            tanks.map { TankDay.Empty(it) },
            units = emptyList(),
            weights = UnitWeights(emptyList()),
        )

    /** Le contenu fait la largeur de la fenêtre moins 32 dp de marges. */
    @Test
    fun `la journee a gauche et les bacs a droite des 520 dp de contenu, une colonne en dessous ou en tres gros texte`() {
        val tanks = listOf(tank("A", 1_000))
        val state = TodayUiState(loaded = true, tanks = tanks, day = dayOf(tanks))
        for ((width, mode, beside) in listOf(
            Triple(551, ScreenPreviewMode.Light, false),
            Triple(552, ScreenPreviewMode.Light, true),
            Triple(900, ScreenPreviewMode.Largest, false),
        )) {
            runDesktopComposeUiTest(width = width, height = 780) {
                setContent { ScreenPreviewFrame(mode) { TodayContent(state) } }
                val day = onAllNodes(hasText("Aucun lot en cours"))[0].getUnclippedBoundsInRoot()
                val beds = onNode(hasText("Tes bacs")).getUnclippedBoundsInRoot()
                assertEquals(beside, beds.left > day.right, "$width, $mode")
                assertEquals(beside, beds.top < day.top, "$width, $mode")
            }
        }
    }

    /** Deux colonnes de 1 248 dp en feraient 612 chacune ; une seule en garde 640. */
    @Test
    fun `une ferme sans bac n'a qu'une colonne, et le dit`() {
        shows(TodayUiState(loaded = true, day = dayOf(emptyList())), "Pas encore de bac" to 1, "Tes bacs" to 0)
        runDesktopComposeUiTest(width = 1280, height = 800) {
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(TodayUiState(loaded = true, unreadable = true)) } }
            val retry = onNode(hasText("Réessayer")).getUnclippedBoundsInRoot()
            assertEquals(PiscaLayout.proseMaxWidth, retry.right - retry.left)
            // Une lecture ratée ne dit pas qu'il n'y a pas de bac.
            onNode(hasText("Pas encore de bac", substring = true)).assertDoesNotExist()
        }
    }

    /** Une carte large ne réserve pas la hauteur d'un dessin aussi large qu'elle : rien que sa marge sous l'état du lot. */
    @Test
    fun `une carte large s'arrete sous l'etat de son lot`() {
        val tanks = listOf(tank("A", 1_000), tank("B", 503))
        runDesktopComposeUiTest(width = 1280, height = 800) {
            val state = TodayUiState(loaded = true, tanks = tanks, day = dayOf(tanks))
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(state) } }
            val card = onNode(hasText("A") and hasText("Aucun lot en cours")).getUnclippedBoundsInRoot()
            // Dans l'arbre détaillé : les deux lignes de la journée, puis celle de chaque carte.
            val status = onAllNodes(hasText("Aucun lot en cours"), useUnmergedTree = true)[2].getUnclippedBoundsInRoot()
            assertTrue(status.left >= card.left && status.right <= card.right, "$status hors de $card")
            val gap = card.bottom - status.bottom
            assertTrue(gap >= PiscaSpacing.space3 - 1.dp && gap <= PiscaSpacing.space3 + 1.dp, "$gap sous l'état du lot")
        }
    }

    /** Une lecture encore en cours ne laisse pas une moitié d'écran vide. */
    @Test
    fun `sans journee lue, les bacs prennent la premiere colonne`() =
        runDesktopComposeUiTest(width = 1280, height = 800) {
            val state = TodayUiState(loaded = true, tanks = listOf(tank("A", 1_000)))
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(state) } }
            assertEquals(PiscaLayout.marginCompact, onNode(hasText("Tes bacs")).getUnclippedBoundsInRoot().left)
        }

    /** Sur une tablette, la barre est à gauche : ni la journée, ni les bacs, ni l'annonce ne passent dessous. */
    @Test
    fun `rien ne passe sous la barre de gauche`() {
        val tanks = listOf(tank("A", 1_000))
        val state = TodayUiState(loaded = true, tanks = tanks, day = dayOf(tanks), entry = DayEntry(notice = DayNotice.Failed))
        for (width in listOf(600, 1280)) {
            runDesktopComposeUiTest(width = width, height = 800) {
                setContent {
                    CompositionLocalProvider(LocalSideInset provides BAR.dp) {
                        ScreenPreviewFrame(ScreenPreviewMode.Light) { TodayContent(state) }
                    }
                }
                for (text in listOf("Aucun lot en cours", "Tes bacs", "Ce n’est pas enregistré")) {
                    val left = onAllNodes(hasText(text, substring = true))[0].getUnclippedBoundsInRoot().left
                    assertTrue(left >= BAR.dp, "$width, $text : $left")
                }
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
                val last = onNode(hasText("Bac F"))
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
    }
}
