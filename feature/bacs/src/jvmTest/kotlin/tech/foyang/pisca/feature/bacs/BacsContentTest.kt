package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BacsContentTest {
    private fun screen(
        mode: ScreenPreviewMode = ScreenPreviewMode.Light,
        content: @Composable () -> Unit,
        check: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 360, height = HEIGHT) {
        setContent { ScreenPreviewFrame(mode, content = content) }
        check()
    }

    @Test
    fun `toucher un bac ouvre sa fiche`() {
        val tanks = emptyTanks(2)
        val opened = mutableListOf<TankId>()
        screen(content = { TanksContent(TanksUiState.Ready(tanks), onOpen = opened::add) }) {
            onNodeWithText("Bac 1", substring = true).performClick()
            assertEquals(listOf(tanks.first().tank.id), opened)
        }
    }

    @Test
    fun `sans bac, la page mene a sa description`() {
        var described = 0
        screen(content = { TanksContent(TanksUiState.Ready(emptyList()), onDescribeTank = { described++ }) }) {
            onNodeWithText("Décrire un bac").performClick()
            assertEquals(1, described)
        }
    }

    @Test
    fun `un bac sans lot mene a la mise en lot, un bac avec un lot non`() {
        var stocked = 0
        val empty = emptyTanks(1).single()
        screen(content = { TankDetailContent(TankDetailUiState.Ready(empty.sheet()), onStock = { stocked++ }) }) {
            onNodeWithText("Mettre un lot dans ce bac").performScrollTo().performClick()
            assertEquals(1, stocked)
        }
        val busy = empty.copy(current = current(empty.tank.id, StockReading.Unknown(null)))
        screen(content = { TankDetailContent(TankDetailUiState.Ready(busy.sheet())) }) {
            onNodeWithText("Mettre un lot dans ce bac").assertDoesNotExist()
            onNodeWithText("Rien n’est encore noté pour ce lot.").assertExists()
        }
    }

    /** Un effectif inconnu, ou une espèce sans modèle, ne devient jamais un chiffre. */
    @Test
    fun `un lot se dit en une ligne, sans chiffre invente`() {
        val lines =
            mapOf(
                known(Estimate(235, 230, 241)) to "Jour 12 · environ 235 dans le bac",
                known(Estimate.exact(1_300)) to "Jour 12 · 1\u202F300 dans le bac",
                StockReading.Unknown(130) to "Jour 12 · au moins 130 dans le bac",
                StockReading.Unknown(null) to "Jour 12 · nombre inconnu",
                null to "Jour 12",
            )
        for ((stock, line) in lines) assertEquals(line, written { inBrief(current(TankId.new(), stock)) })
    }

    @Test
    fun `chaque evenement se dit en une ligne`() {
        fun francs(amount: Long) = Money(amount, CurrencyCode.XAF)
        val lines =
            mapOf(
                HusbandryEntry.Sale(40) to "Vente : 40",
                HusbandryEntry.Sale(40, 24_000, countEstimated = true) to "Vente : environ 40, soit 24 kg",
                HusbandryEntry.Sale(null, 24_000) to "Vente : 24 kg",
                HusbandryEntry.Count(130, partial = true) to "Comptage d’une partie : au moins 130",
                HusbandryEntry.StockDeclared(150L..200L) to "Nombre d’après toi : entre 150 et 200",
                HusbandryEntry.StockDeclared(200L..200L) to "Nombre d’après toi : 200",
                HusbandryEntry.StockDeclared(null) to "Nombre inconnu, d’après toi",
                HusbandryEntry.OpeningCosts(0, francs(0), francs(5_000)) to "Dépenses d’avant : 5 000 F",
                HusbandryEntry.OpeningCosts(9, francs(19_500), francs(0)) to "Dépenses d’avant : 9 sacs d’aliment à 19 500 F",
            )
        for ((entry, line) in lines) assertEquals(line, written { eventText(entry, emptyMap()).orEmpty() }.plainSpaces())
    }

    /** Une reprise résume des semaines : la dater d'aujourd'hui serait faux. */
    @Test
    fun `une reprise ne montre pas de date, une saisie si`() {
        val deaths = HusbandryEntry.Deaths(12)
        events(event(deaths, RecordSource.Takeover)) {
            onNodeWithText("noté au début du suivi").assertExists()
            onNodeWithText("il y a 3 jours").assertDoesNotExist()
        }
        events(event(deaths, RecordSource.Entry)) {
            onNodeWithText("il y a 3 jours").assertExists()
            onNodeWithText("noté au début du suivi").assertDoesNotExist()
        }
    }

    @Test
    fun `la fiche montre les cinq derniers evenements`() =
        events(*Array(6) { event(HusbandryEntry.Deaths(it + 1L)) }) {
            for (shown in 1..5) onNodeWithText("Morts : $shown").assertExists()
            onNodeWithText("Morts : 6").assertDoesNotExist()
        }

    private fun event(
        entry: HusbandryEntry,
        source: RecordSource = RecordSource.Entry,
    ) = LocalDate(2026, 12, 26).let { HusbandryEvent(PiscaId.new(), entry, it.atStartOfDayIn(TimeZone.UTC), it, source, false) }

    /** La fiche d'un bac dont le lot a ces événements, du plus récent au plus ancien. */
    private fun events(
        vararg events: HusbandryEvent,
        check: ComposeUiTest.() -> Unit,
    ) {
        val tank = emptyTanks(1).single()
        val sheet = tank.copy(current = current(tank.tank.id, null)).sheet().copy(events = events.toList())
        screen(content = { TankDetailContent(TankDetailUiState.Ready(sheet)) }, check = check)
    }

    /** Un téléphone remis à une date passée ne date rien de l'avenir. */
    @Test
    fun `un jour passe se dit en mots, et jamais en jours negatifs`() {
        val words = mapOf(-1 to "aujourd’hui", 0 to "aujourd’hui", 1 to "hier", 12 to "il y a 12 jours")
        for ((days, said) in words) assertEquals(said, written { ago(days) })
    }

    @Test
    fun `le rythme econome se dit, le rythme normal non`() {
        fun sheet(pace: FeedingPace) = TankDetailUiState.Ready(emptyTanks(1).single().sheet().copy(feeding = FeedingChoices(pace = pace)))
        screen(content = { TankDetailContent(sheet(FeedingPace.Economy)) }) { onNodeWithText("Rythme économie").assertExists() }
        screen(content = { TankDetailContent(sheet(FeedingPace.Normal)) }) { onNodeWithText("Rythme économie").assertDoesNotExist() }
    }

    /** Un texte très grossi a besoin de la place du dessin : les mots de la fiche viennent tout de suite. */
    @Test
    fun `le dessin du bac s'efface en texte tres grossi`() {
        fun drawing(mode: ScreenPreviewMode): Dp {
            var room = 0.dp
            screen(mode, { TankDetailContent(TankDetailUiState.Ready(stockedSheet)) }) {
                val words = onNodeWithText("L d’eau", substring = true).getUnclippedBoundsInRoot().bottom
                room = onNodeWithText("Lot en cours").getUnclippedBoundsInRoot().top - words
            }
            return room
        }
        assertTrue(drawing(ScreenPreviewMode.Light) > DRAWING.dp)
        assertTrue(drawing(ScreenPreviewMode.Largest) < DRAWING.dp)
    }

    @Test
    fun `les repas disent la methode, les heures et les quantites de l'eleveur`() {
        val hours = listOf(LocalTime(7, 0), LocalTime(17, 30))
        val own =
            FeedingChoices(
                times = hours,
                ownPct = 2.5,
                // Écrites dans un autre ordre que les heures : chacune se relit à la sienne, pas à son rang.
                ownQuantities = mapOf(hours.last() to FeedQuantity.Grams(300), hours.first() to FeedQuantity.Units(3, "u")),
            )
        assertEquals("7 h, 17 h 30", written { timesText(FeedingMode.Satiety, own, emptyMap()) }.plainSpaces())
        assertEquals(
            "7 h : 1,5 × boîte\n17 h 30 : 300 g",
            written { timesText(FeedingMode.OwnQuantities, own, mapOf("u" to null)) }.plainSpaces(),
        )
        assertEquals("Pas encore choisies", written { timesText(FeedingMode.Satiety, FeedingChoices(), emptyMap()) })
        assertEquals("Mon pourcentage : 2,5 % du poids total par jour", written { wayText(FeedingMode.OwnPercent, own) }.plainSpaces())
        assertEquals(
            "Mon pourcentage : 10 % du poids total par jour",
            written { wayText(FeedingMode.OwnPercent, FeedingChoices(ownPct = 10.0)) }.plainSpaces(),
        )
    }

    @Test
    fun `le bout de la liste ne reste jamais sous la barre`() {
        val tanks = TanksUiState.Ready(emptyTanks(3))
        for (mode in ScreenPreviewMode.entries) {
            screen(mode, { TanksContent(tanks, contentPadding = PaddingValues(bottom = BAR.dp)) }) {
                onRoot().performTouchInput { repeat(SWIPES) { swipeUp() } }
                val bottom = onNode(hasText("Bac 3", substring = true)).getUnclippedBoundsInRoot().bottom
                assertTrue(bottom <= (HEIGHT - BAR).dp, "$mode : $bottom")
            }
        }
    }

    private fun known(fish: Estimate) = StockReading.Known(StockEstimate(fish, EstimateBasis.Count, daysSinceCount = 3))

    private fun written(text: @Composable () -> String): String {
        var written = ""
        runDesktopComposeUiTest {
            setContent { written = text() }
            waitForIdle()
        }
        return written
    }

    /** Les espaces insécables d'un nombre ou d'une unité, comptées comme des espaces : le formateur a ses propres tests. */
    private fun String.plainSpaces() = replace('\u202F', ' ').replace('\u00A0', ' ')

    private companion object {
        const val HEIGHT = 780
        const val BAR = 96
        const val SWIPES = 8
        const val DRAWING = 100
    }
}
