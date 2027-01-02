package tech.foyang.pisca.feature.bacs.feeding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** L'écran de la méthode, touché comme un éleveur le toucherait. */
@OptIn(ExperimentalTestApi::class)
class FeedingContentTest {
    private class Form(
        start: FeedingEntry,
    ) : FeedingActions by IdleFeedingActions {
        var state by mutableStateOf(FeedingUiState(FeedingPhase.Form, previewDesk, start))

        override fun edit(change: (FeedingEntry) -> FeedingEntry) {
            state = state.copy(entry = change(state.entry))
        }

        override fun choose(mode: FeedingMode) {
            state = state.copy(entry = previewDesk.choose(state.entry, mode), answers = null)
        }

        override fun ask(answers: List<Boolean>) {
            state = state.copy(answers = answers)
        }
    }

    private fun on(
        start: FeedingEntry = previewDesk.start,
        check: ComposeUiTest.(Form) -> Unit,
    ) = runDesktopComposeUiTest(width = 360, height = 2_400) {
        val form = Form(start)
        setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { FeedingContent(form.state, form) } }
        check(form)
    }

    private fun ComposeUiTest.tap(text: String) = onNodeWithText(text).performScrollTo().performClick()

    private fun Form.hours() = state.entry.meals.map { it.time.hour }

    @Test
    fun `trois non menent a la satiete, expliquee, et l'eleveur la prend`() =
        on(previewDesk.choose(previewDesk.start, FeedingMode.Calculated)) { form ->
            tap("Je ne sais pas")
            for (question in listOf(
                "Restes-tu les voir manger\u00a0?",
                "Connais-tu leur nombre, même à peu près\u00a0?",
                "Donnes-tu toujours la même quantité\u00a0?",
            )) {
                onNodeWithText(question).assertExists()
                tap("Non")
            }
            onNodeWithText("arrête quand ils ne viennent plus", substring = true).assertExists()
            onNodeWithText("Enregistrer").assertDoesNotExist()
            tap("Prendre cette méthode")
            assertEquals(FeedingMode.Satiety, form.state.entry.mode)
            onNodeWithText("Enregistrer").assertExists()
        }

    @Test
    fun `un oui arrete les questions`() =
        on { form ->
            tap("Je ne sais pas")
            tap("Non")
            tap("Oui")
            tap("Prendre cette méthode")
            assertEquals(FeedingMode.Calculated, form.state.entry.mode)
            onNodeWithText("Pisca choisit", substring = true).assertIsSelected()
            onNodeWithText("Pisca ne connaît pas encore leur nombre", substring = true).assertExists()
        }

    @Test
    fun `une quantite dite vaut pour tous les repas en un geste`() =
        on { form ->
            tap("Mes quantités")
            tap("bol")
            onAllNodesWithText("Quantité")[0].performTextInput("2,5")
            tap("La même à tous les repas")
            assertEquals(
                List(4) { 5L },
                form.state.entry.meals
                    .map { it.amount },
            )
            onNodeWithText("La même à tous les repas").assertDoesNotExist()
        }

    @Test
    fun `laisser Pisca choisir les heures ne perd pas les quantites tapees`() =
        on { form ->
            tap("Mes quantités")
            tap("bol")
            onAllNodesWithText("Quantité")[0].performTextInput("2,5")
            form.choose(FeedingMode.Calculated)
            waitForIdle()
            onNodeWithText("Pisca choisit", substring = true).performScrollTo().performClick()
            assertEquals(emptyList(), form.hours())
            tap("Mes quantités")
            assertEquals(
                listOf(5L, null, null, null),
                form.state.entry.meals
                    .map { it.amount },
            )
        }

    @Test
    fun `un repas se retire, et la journee se remplit`() =
        on { form ->
            onNodeWithContentDescription("Retirer le repas de 11\u00a0h").performClick()
            assertEquals(listOf(7, 15, 19), form.hours())
            tap("Remplir la journée")
            onNodeWithContentDescription("Premier repas\u00a0: plus").performClick()
            onNodeWithText("Valider").performClick()
            assertEquals(
                LocalTime(7, 15),
                form.state.entry.meals
                    .first()
                    .time,
            )
            assertEquals(listOf(7, 11, 15), form.hours())
        }

    @Test
    fun `remplir la journee part des heures de l'eleveur, a la minute pres`() {
        val own = listOf(LocalTime(6, 50), LocalTime(18, 0))
        on(previewDesk.start.withTimes(own)) { form ->
            tap("Remplir la journée")
            onNodeWithText("Valider").performClick()
            val filled = listOf(LocalTime(6, 50), LocalTime(10, 50), LocalTime(14, 50))
            assertEquals(filled, form.state.entry.meals.map { it.time })
        }
    }

    @Test
    fun `une table jamais choisie se dit, et la choisir le fait taire`() =
        on(previewDesk.choose(previewDesk.start, FeedingMode.Calculated)) { form ->
            onNodeWithText("Tu n’as pas encore choisi", substring = true).assertExists()
            tap("Table de terrain")
            assertEquals(RationTable.Field, form.state.entry.table)
            onNodeWithText("Tu n’as pas encore choisi", substring = true).assertDoesNotExist()
        }

    @Test
    fun `la proposition se dit, et se tait des que l'eleveur change quelque chose`() =
        on {
            onNodeWithText("Ces réponses sont une proposition", substring = true).assertExists()
            tap("Mon pourcentage")
            onNodeWithText("Ces réponses sont une proposition", substring = true).assertDoesNotExist()
        }

    @Test
    fun `une heure s'ajoute seulement si elle existe et n'est pas deja prise`() =
        on { form ->
            tap("Ajouter un repas")
            onNodeWithText("Valider").assertIsNotEnabled()
            onNodeWithText("Heure").performTextInput("7")
            onNodeWithText("Il y a déjà un repas à cette heure.").assertExists()
            onNodeWithText("Valider").assertIsNotEnabled()
            onNodeWithText("Minutes").performTextInput("60")
            onNodeWithText("Écris une heure entre 0 et 23", substring = true).assertExists()
            onNodeWithText("Valider").assertIsNotEnabled()
            onNodeWithText("Minutes").performTextReplacement("45")
            onNodeWithText("Valider").performClick()
            assertEquals(
                LocalTime(7, 45),
                form.state.entry.meals[1]
                    .time,
            )
        }
}
