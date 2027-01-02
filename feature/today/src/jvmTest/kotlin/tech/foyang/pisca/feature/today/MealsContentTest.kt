package tech.foyang.pisca.feature.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.model.TankId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La journée, touchée comme par un doigt : ce qu'elle dit, et le geste que chaque bouton envoie. */
@OptIn(ExperimentalTestApi::class)
class MealsContentTest {
    private val sent = mutableListOf<String>()
    private var opened by mutableStateOf<MealKey?>(null)
    private val actions =
        object : DayActions {
            override fun open(key: MealKey?) {
                opened = key
            }

            override fun adjust(
                key: MealKey,
                up: Boolean,
            ) {
                sent += "adjust ${key.rank} $up"
            }

            override fun feed(
                key: MealKey,
                quantity: FeedQuantity?,
                at: LocalTime?,
            ) {
                sent += "feed ${key.rank} ${(quantity as? FeedQuantity.Units)?.halfUnits ?: quantity} $at"
            }

            override fun note(
                key: MealKey,
                appetite: Appetite,
            ) {
                sent += "note ${key.rank} $appetite"
            }

            override fun undo(key: MealKey) {
                sent += "undo ${key.rank}"
            }

            override fun refresh() {
                sent += "refresh"
            }
        }

    private fun shows(
        real: RealFarm,
        onStock: (TankId) -> Unit = {},
        check: ComposeUiTest.() -> Unit,
    ) {
        val state = TodayUiState(loaded = true, tanks = real.tanks, day = real.day())
        runDesktopComposeUiTest(width = 360, height = 1600) {
            setContent {
                ScreenPreviewFrame(ScreenPreviewMode.Light) {
                    TodayContent(state.copy(entry = DayEntry(opened = opened)), actions = actions, onStock = onStock)
                }
            }
            check()
        }
    }

    @Test
    fun `un repas passe est pas encore note, jamais en retard ni compte comme zero`() =
        shows(RealFarm().fedYesterday().at(11, 20)) {
            onNodeWithText("Pas encore notés").assertExists()
            onNode(
                hasContentDescription("7 heures, pas encore noté, Bac 1, Prévu : 5,5\u00A0boîtes · 990\u00A0g", substring = true),
            ).assertExists()
            onNodeWithText("11\u00A0h · Bac 1").assertExists()
            onNodeWithText("Plus tard").assertExists()
            onNode(hasText("retard", substring = true)).assertDoesNotExist()
            // Une boîte vide serait un repas compté comme zéro.
            onNode(hasText("0\u00A0boîte", substring = true)).assertDoesNotExist()
            onNode(hasText("Comme hier", substring = true)).assertExists()
            onNodeWithContentDescription("un peu plus").performClick()
            onNodeWithContentDescription("Nourri, Bac 1, 5,5\u00A0boîtes · 990 grammes, repas de 11 heures").performClick()
            assertEquals(listOf("adjust 2 true", "feed 2 null null"), sent)
        }

    @Test
    fun `« autre quantite » part de la quantite proposee et de l'heure prevue`() =
        with(RealFarm().fedYesterday().at(11, 20)) {
            shows(this) {
                opened = key(1)
                waitForIdle()
                onNode(hasText("5,5") and hasSetTextAction()).performTextReplacement("6")
                onNodeWithContentDescription("un quart d’heure plus tard").performClick()
                onNodeWithText("Enregistrer").performClick()
                assertEquals(listOf("feed 1 12 07:15"), sent)
            }
        }

    @Test
    fun `un bac sans lot le dit et mene a la mise d'un lot, une methode proposee se dit`() {
        var stocked: TankId? = null
        val real = RealFarm().fedYesterday().at(6)
        shows(real, onStock = { stocked = it }) {
            onNodeWithText("Aucun lot en cours").assertExists()
            onNode(hasText("proposition de Pisca", substring = true)).assertExists()
            onNodeWithContentDescription("Mettre un lot dans Étang du bas").performScrollTo().performClick()
            assertEquals(real.tanks.last().id, stocked)
        }
    }

    /** Trois réponses d'un même geste : aucune n'est seule dessous. */
    @Test
    fun `les trois reponses tiennent sur une rangee de largeurs egales`() {
        val real = RealFarm().fedYesterday().at(7, 5)
        runBlocking { real.day().line(real.key(1))!!.let { real.gestures.feed(it.tank.plan, it.meal) } }
        shows(real) {
            val answers = listOf("Tout mangé vite", "Il en reste", "N’a pas mangé").map { onNodeWithText(it).getUnclippedBoundsInRoot() }
            assertEquals(1, answers.map { it.top }.distinct().size)
            assertEquals(1, answers.map { it.bottom }.distinct().size)
            val widths = answers.map { (it.right - it.left).value }
            assertTrue(widths.max() - widths.min() <= 1f, "$widths")
            onNodeWithText("N’a pas mangé").performClick()
            assertEquals(listOf("note 1 Refused"), sent)
        }
    }

    /** « Maintenant » domine : son bouton prend toute la place entre « − » et « + ». */
    @Test
    fun `le bouton du repas a donner prend la largeur de sa carte`() =
        shows(RealFarm().fedYesterday().at(7, 5)) {
            val feed = hasContentDescription("repas de 7 heures", substring = true) and hasClickAction()
            val button = onNode(feed).getUnclippedBoundsInRoot()
            val less = onNodeWithContentDescription("un peu moins").getUnclippedBoundsInRoot()
            val more = onNodeWithContentDescription("un peu plus").getUnclippedBoundsInRoot()
            assertTrue((button.left - less.right) <= PiscaSpacing.space2 && (more.left - button.right) <= PiscaSpacing.space2)
        }
}
