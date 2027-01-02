package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.model.CurrencyCode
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

/** L'écran, touché comme par un doigt : chaque champ écrit sa réponse, et ce que l'app comprend suit. */
@OptIn(ExperimentalTestApi::class)
class StockingContentTest {
    private val today = LocalDate(2026, 12, 29)
    private val desk =
        StockingDesk(
            tank = Tank(TankId.new(), FarmId.new(), "Bac 1", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety),
            today = today,
            currency = CurrencyCode.XAF,
            species = RealSpecies.clarias,
            underWay = true,
            occupied = false,
        )
    private var entry by mutableStateOf(StockingEntry(underWay = true, stockedOn = LocalDate(2026, 7, 20)))

    private fun ComposeUiTest.show() =
        setContent {
            PiscaTheme {
                StockingContent(
                    StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry)),
                    edit = { change -> entry = change(entry) },
                )
            }
        }

    private fun ComposeUiTest.write(
        label: String,
        text: String,
    ) = onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextInput(text)

    @Test
    fun `tous les champs d'une reprise arrivent dans la saisie`() =
        runComposeUiTest {
            show()
            write("Au moins", "150")
            write("Au plus", "200")
            write("Poids moyen aujourd’hui", "600")
            onNodeWithText("Ajouter ce que je sais").performScrollTo().performClick()
            write("Nombre au départ", "300")
            write("Poids d’un seul", "10")
            write("Prix d’un seul", "150")
            write("Poids de vente visé", "500")
            write("Morts", "22")
            write("Vendus", "40")
            write("Vendus, en kilos", "24,5")
            write("Total des ventes", "48000")
            write("Sacs d’aliment", "9")
            write("Prix d’un sac", "19500")
            write("Autres dépenses, en tout", "10000")
            waitForIdle()
            assertEquals(
                StockingEntry(
                    underWay = true,
                    stockedOn = LocalDate(2026, 7, 20),
                    stockedCount = 300,
                    stockedWeightG = 10,
                    unitPrice = 150,
                    targetWeightG = 500,
                    low = 150,
                    high = 200,
                    meanWeightG = 600,
                    deaths = 22,
                    soldCount = 40,
                    soldWeightG = 24_500,
                    soldTotal = 48_000,
                    feedBags = 9,
                    bagPrice = 19_500,
                    otherSpending = 10_000,
                ),
                entry,
            )
        }

    @Test
    fun `repliee mais remplie, la partie facultative dit ce qu'elle contient`() =
        runComposeUiTest {
            show()
            onNodeWithText("Ajouter ce que je sais").performScrollTo().performClick()
            write("Morts", "1")
            write("Vendus, en kilos", "24")
            write("Sacs d’aliment", "9")
            onNodeWithText("Replier").performScrollTo().performClick()
            onNodeWithText("Modifier ce que je sais").assertExists()
            onNodeWithText("1\u00A0mort · 24\u00A0kg vendus · 9\u00A0sacs").assertExists()
            // Un lot qui commence n'a ni morts ni dépenses passées : elles ne comptent pas, le résumé se tait.
            entry = entry.copy(underWay = false)
            waitForIdle()
            onNodeWithText("Ajouter ce que je sais").assertExists()
        }

    @Test
    fun `la date proposee suit la reponse, sauf si l'eleveur en a choisi une`() =
        runComposeUiTest {
            show()
            onNodeWithText("Il commence").performClick()
            assertEquals(LocalDate(2026, 7, 20), entry.stockedOn)
            entry = desk.blank()
            waitForIdle()
            onNodeWithText("Il commence").performClick()
            assertEquals(today, entry.stockedOn)
            onNodeWithText("Il est déjà en cours").performClick()
            assertEquals(null, entry.stockedOn)
        }

    @Test
    fun `le calendrier rend le jour choisi`() =
        runComposeUiTest {
            show()
            onNodeWithText("20 juillet 2026").performScrollTo().performClick()
            onNodeWithText("Choisir").performClick()
            waitForIdle()
            assertEquals(LocalDate(2026, 7, 20), entry.stockedOn)
            onNodeWithText("il y a 162 jours").assertExists()
        }

    @Test
    fun `sur grand ecran, rien ne passe sous la barre de gauche`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalSideInset provides BAR) {
                    PiscaTheme { StockingContent(StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry))) }
                }
            }
            for (text in listOf("Mettre un lot dans ce bac", "Où en est ce lot ?")) {
                assertTrue(onNodeWithText(text).getUnclippedBoundsInRoot().left >= BAR, text)
            }
        }

    private companion object {
        val BAR = 112.dp
    }
}
