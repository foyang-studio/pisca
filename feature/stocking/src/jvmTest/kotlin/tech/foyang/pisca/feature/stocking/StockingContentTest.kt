package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingProblem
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
import kotlin.test.assertFalse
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
            onNodeWithText("Déjà en cours").performClick()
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
            for (text in listOf("Mettre un lot", "Où en est ce lot ?")) {
                assertTrue(onNodeWithText(text).getUnclippedBoundsInRoot().left >= BAR, text)
            }
        }

    /** Un petit téléphone, puis le même avec son clavier ouvert : le bouton est là sans rien faire défiler. */
    @Test
    fun `le bouton reste sous la main, clavier ouvert compris`() {
        for (height in listOf(640, 340)) {
            runDesktopComposeUiTest(width = 360, height = height) {
                show()
                onNodeWithText("Suivre ce lot").assertIsDisplayed()
                onNodeWithText("Ajouter ce que je sais").performScrollTo()
                onNodeWithText("Suivre ce lot").assertIsDisplayed()
            }
        }
    }

    /** Un téléphone, une moitié de pliable, un clavier ouvert, puis un texte très grossi. */
    @Test
    fun `tout en bas du formulaire, la fleche repond et le titre se lit`() {
        for ((height, mode) in listOf(640, 440, 300).map { it to ScreenPreviewMode.Light } + (780 to ScreenPreviewMode.Largest)) {
            runDesktopComposeUiTest(width = 360, height = height) {
                var backs = 0
                setContent {
                    ScreenPreviewFrame(mode) {
                        StockingContent(StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry)), onBack = { backs++ })
                    }
                }
                val form = hasScrollAction() and hasAnyDescendant(hasText("Où en est ce lot ?"))
                onNode(form).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(0f, FAR)) }
                waitForIdle()
                onNodeWithText("Où en est ce lot ?").assertIsNotDisplayed()
                onNodeWithText("Mettre un lot").assertIsDisplayed()
                onNodeWithContentDescription("Retour").performClick()
                assertEquals(1, backs, "$height, $mode")
            }
        }
    }

    @Test
    fun `le titre tient sur une ligne`() =
        runDesktopComposeUiTest(width = 360, height = 780) {
            show()
            val title = onNodeWithText("Mettre un lot").getUnclippedBoundsInRoot()
            assertTrue(title.bottom - title.top < ONE_LINE, "${title.bottom - title.top}")
        }

    /** La réponse refusée est loin du bouton, dans une partie repliée : elle vient sous les yeux, à chaque appui. */
    @Test
    fun `un appui refuse montre la premiere reponse a corriger`() =
        runDesktopComposeUiTest(width = 360, height = 640) {
            entry = entry.copy(low = 150, high = 200, feedBags = 9)
            var problems by mutableStateOf(emptyList<StockingProblem>())
            setContent {
                PiscaTheme {
                    StockingContent(
                        StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry), problems),
                        onSubmit = { problems = desk.problems(entry) },
                    )
                }
            }
            val wrong = "Écris le nombre de sacs et le prix d’un sac, ou laisse les deux vides."
            repeat(2) {
                onNodeWithText("Suivre ce lot").performClick()
                waitForIdle()
                onNodeWithText(wrong).assertIsDisplayed()
                onNodeWithText("Où en est ce lot ?").performScrollTo()
                onNodeWithText(wrong).assertIsNotDisplayed()
            }
        }

    @Test
    fun `chaque probleme a sa place, et les parties repliees s'ouvrent`() {
        val started = StockingEntry(underWay = true, headcount = Headcount.FromStart)
        assertEquals(Spot.Count, StockingProblem.StartCountZero.spot(started))
        assertEquals(Spot.Bought, StockingProblem.StartCountZero.spot(started.copy(headcount = Headcount.Approximate)))
        assertEquals(Spot.Bought, StockingProblem.TargetWeightZero.spot(StockingEntry(underWay = false)))
        assertEquals(Spot.Summary, StockingProblem.MoreGoneThanStocked.spot(started))
        assertEquals(listOf(Spot.Bought, Spot.Gone, Spot.Spent, Spot.Summary), Spot.entries.filter { it.folded })
    }

    /** Ce que l'app comprend se lit au-dessus du bouton, et les silures du bac dessiné arrivent avec la réponse. */
    @Test
    fun `la reponse se lit tout de suite, et le bac se peuple`() =
        runComposeUiTest {
            show()
            assertFalse(StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry)).inhabited)
            write("Au moins", "220")
            write("Au plus", "250")
            waitForIdle()
            onNodeWithText("Environ 235 dans le bac, 194\u00A0kg en tout").assertExists()
            assertTrue(StockingUiState(StockingPhase.Form, desk, entry, desk.preview(entry)).inhabited)
            entry = StockingEntry(underWay = false, stockedOn = today, stockedCount = 400)
            waitForIdle()
            onNodeWithText("À la récolte, ce bac sera trop plein.").assertExists()
        }

    private companion object {
        val ONE_LINE = 56.dp
        val BAR = 112.dp
        const val FAR = 100_000f
    }
}
