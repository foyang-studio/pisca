package tech.foyang.pisca.app

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** L'app entière, sur une vraie base : d'un bac vide, son lot s'enregistre, et la fiche le montre au retour, habitée. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class StockFromTankTest {
    /** Les écrans lisent sur le fil principal, que la JVM de test n'a pas. */
    @BeforeTest
    fun mainThread() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun noMainThread() = Dispatchers.resetMain()

    @Test
    fun `d'un bac vide a sa fiche avec son lot et ses poissons`() =
        app {
            tap(tab("Bacs"))
            tap(hasText(TANK) and hasClickAction())
            sees(hasText(EMPTY))
            val before = fish()

            tap(hasText("Mettre un lot dans ce bac") and hasClickAction())
            val count = hasText("Nombre") and hasSetTextAction()
            sees(count)
            onNode(count).performScrollTo().performTextInput("240")
            scrollTo("Démarrer le lot")
            sees(hasText("C’est enregistré."))
            scrollTo("Terminer")

            sees(hasText("Lot en cours"))
            sees(hasText("240", substring = true))
            assertEquals(0, count(hasText(EMPTY)))
            passes("le bac a un lot, et aucun silure") { fish() > before + FISH }

            tap(hasContentDescription("Retour"))
            sees(isHeading() and hasText("Tes bacs"))
            // La liste est relue : rien ne lit plus la base quand le test la ferme.
            sees(hasText(TANK, substring = true) and hasText("240 dans le bac", substring = true))
            assertEquals(0, count(hasText("Aucun lot en cours", substring = true)), "la liste montre encore un bac vide")

            // Aujourd'hui dit le même lot, et mène au choix de sa méthode.
            tap(tab("Aujourd’hui"))
            sees(hasText(TANK) and hasText("240 dans le bac", substring = true))
            val choose = hasText("Choisir ma méthode pour $TANK") and hasClickAction()
            sees(choose)
            // Par son action : la barre flotte peut-être au-dessus de lui.
            onNode(choose).performSemanticsAction(SemanticsActions.OnClick)
            sees(isHeading() and hasText("Comment le nourrir"))
            sees(hasText("Enregistrer") and hasClickAction())
        }

    /** Les points nettement plus sombres que l'eau à leur hauteur, au milieu du bac dessiné de la fiche. */
    private fun ComposeUiTest.fish(): Int {
        waitForIdle()
        val top = bottomOf(hasText("000 L d’eau", substring = true))
        val bottom = onNode(hasText(EMPTY) or hasText("Lot en cours")).fetchSemanticsNode().boundsInRoot.top
        val map = onRoot().captureToImage().toPixelMap()
        val middle = (map.width / 2 - HALF)..(map.width / 2 + HALF)
        return (top.toInt() until bottom.toInt() - WAVE).sumOf { y -> darker(map, y, middle) }
    }

    private fun darker(
        map: PixelMap,
        y: Int,
        columns: IntRange,
    ): Int {
        val row = columns.map { map[it, y].luminance() }
        val water = row.sorted()[row.size / 2]
        return row.count { it < water - DARKER }
    }

    private fun ComposeUiTest.bottomOf(matcher: SemanticsMatcher) = onNode(matcher).fetchSemanticsNode().boundsInRoot.bottom

    private fun app(play: ComposeUiTest.() -> Unit) {
        val directory = Files.createTempDirectory("pisca")
        val graph = AppGraph(appStorage(directory.toString()))
        val koin = graph.koin.koin
        runBlocking { koin.get<CompleteWelcome>()(answers) }
        try {
            runDesktopComposeUiTest(width = 400, height = 1_200) {
                mainClock.autoAdvance = false
                setContent { App(graph) }
                val opening = hasContentDescription("Pisca")
                sees(opening)
                onNode(opening).performClick()
                passes("l'ouverture reste") { count(opening) == 0 }
                mainClock.autoAdvance = true
                play()
            }
        } finally {
            graph.koin.close()
            directory.toFile().deleteRecursively()
        }
    }

    private fun tab(name: String) = hasText(name) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun ComposeUiTest.tap(matcher: SemanticsMatcher) {
        sees(matcher)
        onNode(matcher).performClick()
    }

    private fun ComposeUiTest.scrollTo(button: String) {
        val matcher = hasText(button) and hasClickAction()
        sees(matcher)
        onNode(matcher).performScrollTo().performClick()
    }

    private fun ComposeUiTest.sees(matcher: SemanticsMatcher) = passes("absent : ${matcher.description}") { count(matcher) > 0 }

    private fun ComposeUiTest.count(matcher: SemanticsMatcher) =
        onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    /** La base répond en temps réel : il avance avec celui de Compose. */
    private fun ComposeUiTest.passes(
        problem: String,
        condition: () -> Boolean,
    ) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { problem }
            mainClock.advanceTimeByFrame()
            Thread.sleep(FRAME_MILLIS)
        }
    }

    /** Les réponses de l'accueil. Sans espèce, le nombre du jour ne serait pas estimé. */
    private val answers =
        FarmDraft(
            name = null,
            countryCode = "CM",
            timeZone = "Africa/Douala",
            speciesId = "clarias-gariepinus",
            cycleStarted = false,
            measuringBoxGrams = null,
            tanks = listOf(TankDraft(TANK, TankType.Tarp, TankShape.Known(4_000))),
        )

    private companion object {
        const val TANK = "Bac du puits"
        const val EMPTY = "Aucun lot dans ce bac"
        const val TIMEOUT = 20_000L
        const val FRAME_MILLIS = 5L
        const val HALF = 60
        const val WAVE = 48
        const val DARKER = 0.1f
        const val FISH = 100
    }
}
