package tech.foyang.pisca.feature.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode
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
        onFeeding: (TankId) -> Unit = {},
        mode: ScreenPreviewMode = ScreenPreviewMode.Light,
        check: ComposeUiTest.() -> Unit,
    ) {
        val state = TodayUiState(loaded = true, tanks = real.tanks, day = real.day())
        runDesktopComposeUiTest(width = WIDTH, height = 1600) {
            setContent {
                ScreenPreviewFrame(mode) {
                    val shown = state.copy(entry = DayEntry(opened = opened))
                    TodayContent(shown, actions = actions, onStock = onStock, onFeeding = onFeeding)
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
            // Dans la journée, puis sur sa carte.
            onAllNodesWithText("Aucun lot en cours").assertCountEquals(2)
            onNode(hasText("proposition de Pisca", substring = true)).assertExists()
            onNodeWithContentDescription("Mettre un lot dans Étang du bas").performScrollTo().performClick()
            assertEquals(real.tanks.last().id, stocked)
        }
    }

    @Test
    fun `une methode proposee mene a son choix, une methode choisie ne demande plus rien`() {
        var chosen: TankId? = null
        val real = RealFarm().fedYesterday().at(6)
        val choose = "Choisir ma méthode pour Bac 1"
        shows(real, onFeeding = { chosen = it }) {
            onNodeWithText(choose).performScrollTo().performClick()
            assertEquals(real.tanks.first().id, chosen)
            onNode(hasText("Choisir ma méthode pour Étang", substring = true)).assertDoesNotExist()
        }
        real.choices = FeedingChoices(times = listOf(LocalTime(8, 0)))
        shows(real) {
            onNodeWithText(choose).assertDoesNotExist()
            onNode(hasText("proposition de Pisca", substring = true)).assertDoesNotExist()
        }
    }

    /** Cent jours depuis le 21 septembre ; sans nombre de départ, aucun chiffre n'est inventé. */
    @Test
    fun `la carte d'un bac dit le jour de son lot et son nombre`() {
        shows(RealFarm().at(6)) {
            val status = hasText("Jour 100 · environ ", substring = true) and hasText(" dans le bac", substring = true)
            onNode(hasText("Bac 1") and status).assertExists()
        }
        shows(RealFarm(stockedCount = null).at(6)) {
            onNode(hasText("Bac 1") and hasText("Jour 100 · nombre inconnu")).assertExists()
        }
    }

    /** Trois réponses d'un même geste : aucune n'est seule dessous. */
    @Test
    fun `les trois reponses tiennent sur une rangee de largeurs egales`() {
        shows(RealFarm().fedYesterday().at(7, 5).fed()) {
            val answers = listOf("Tout mangé vite", "Il en reste", "N’a pas mangé").map { onNodeWithText(it).getUnclippedBoundsInRoot() }
            assertEquals(1, answers.map { it.top }.distinct().size)
            assertEquals(1, answers.map { it.bottom }.distinct().size)
            val widths = answers.map { (it.right - it.left).value }
            assertTrue(widths.max() - widths.min() <= 1f, "$widths")
            onNodeWithText("N’a pas mangé").performClick()
            assertEquals(listOf("note 1 Refused"), sent)
        }
    }

    /** « Maintenant » domine : son bouton prend toute la carte, entre « − » et « + » s'ils y sont. */
    @Test
    fun `le bouton du repas a donner prend la largeur de sa carte`() {
        val feed = hasContentDescription("repas de 7 heures", substring = true) and hasClickAction()
        val left = PiscaLayout.marginCompact + PiscaSpacing.space4
        shows(RealFarm().fedYesterday().at(7, 5)) {
            val button = onNode(feed).getUnclippedBoundsInRoot()
            val less = onNodeWithContentDescription("un peu moins").getUnclippedBoundsInRoot()
            val more = onNodeWithContentDescription("un peu plus").getUnclippedBoundsInRoot()
            assertEquals(listOf(left, WIDTH.dp - left), listOf(less.left, more.right))
            assertTrue((button.left - less.right) <= PiscaSpacing.space2 && (more.left - button.right) <= PiscaSpacing.space2)
        }
        shows(RealFarm(mode = FeedingMode.Calculated).at(7, 5)) {
            val button = onNode(feed).getUnclippedBoundsInRoot()
            assertEquals(listOf(left, WIDTH.dp - left), listOf(button.left, button.right))
        }
    }

    /** À 200 %, trois colonnes couperaient les mots : les réponses passent à la ligne. */
    @Test
    fun `en tres gros texte, les trois reponses passent a la ligne`() =
        shows(RealFarm().fedYesterday().at(7, 5).fed(), mode = ScreenPreviewMode.Largest) {
            val tops = listOf("Tout mangé vite", "Il en reste", "N’a pas mangé").map { onNodeWithText(it).getUnclippedBoundsInRoot().top }
            assertTrue(tops.distinct().size > 1, "$tops")
        }

    @Test
    fun `la reponse choisie se dit au lecteur d'ecran`() {
        val real = RealFarm().fedYesterday().at(7, 5).fed(Appetite.Leftover)
        opened = real.key(1)
        shows(real) {
            onNodeWithText("Il en reste").assertIsSelected()
            onNodeWithText("Tout mangé vite").assertIsNotSelected()
            onNodeWithText("N’a pas mangé").assertIsNotSelected()
        }
    }

    /** CA-22.3 : l'alerte tient la journée ; elle part si l'éleveur corrige sa réponse ou défait le repas. */
    @Test
    fun `un refus alerte sur l'eau et l'etat du bac, tant qu'il est note`() {
        fun alert(
            real: RealFarm,
            shown: Boolean,
        ) = shows(real) {
            onAllNodesWithText("Bac 1 n’a pas mangé").assertCountEquals(if (shown) 1 else 0)
            onAllNodesWithText("Regarde l’eau", substring = true).assertCountEquals(if (shown) 1 else 0)
        }
        val real = RealFarm().fedYesterday().at(7, 5).fed()
        alert(real, shown = false)
        alert(real.noted(Appetite.Refused), shown = true)
        alert(real.at(15, 10), shown = true)
        alert(real.noted(Appetite.AteFast), shown = false)
        real.noted(Appetite.Refused)
        runBlocking { real.day().line(real.key(1))!!.let { real.gestures.undo(it.tank.plan.batch, it.meal.fed!!) } }
        alert(real, shown = false)
    }

    /** De 7 h prévues à 11 h 20 maintenant : dix-sept quarts d'heure, puis cinq minutes, et pas une de plus. */
    @Test
    fun `l'heure d'un repas s'arrete a maintenant, et s'enregistre telle qu'elle est ecrite`() =
        with(RealFarm().fedYesterday().at(11, 20)) {
            shows(this) {
                opened = key(1)
                waitForIdle()
                val later = onNodeWithContentDescription("un quart d’heure plus tard")
                repeat(18) { later.performClick() }
                later.assertIsNotEnabled()
                onNodeWithText("Enregistrer").performClick()
                assertEquals(listOf("feed 1 11 11:20"), sent)
            }
        }

    private fun RealFarm.noted(appetite: Appetite) =
        apply { runBlocking { day().line(key(1))!!.let { gestures.note(it.tank.plan, it.meal, appetite) } } }

    /** Le premier repas du jour donné, et son appétit noté s'il y en a un. */
    private fun RealFarm.fed(appetite: Appetite? = null) =
        apply {
            runBlocking { day().line(key(1))!!.let { gestures.feed(it.tank.plan, it.meal) } }
            appetite?.let { noted(it) }
        }

    private companion object {
        const val WIDTH = 360
    }
}
