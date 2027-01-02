package tech.foyang.pisca.app

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.dsl.module
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * L'app entière, sur une vraie base dont la lecture des bacs tarde : l'ouverture ne découvre jamais un Aujourd'hui qui se
 * lit comme une ferme vide, et n'attend pas sans fin.
 */
@OptIn(ExperimentalTestApi::class)
class SlowStorageTest {
    /** Les écrans lisent sur le fil principal, que la JVM de test n'a pas. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @BeforeTest
    fun mainThread() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @OptIn(ExperimentalCoroutinesApi::class)
    @AfterTest
    fun noMainThread() = Dispatchers.resetMain()

    @Test
    fun `l'ouverture attend la ferme, puis la découvre avec ses bacs`() =
        slowApp { gate ->
            tapUntilStill()
            assertEquals(1, count(opening), "l'ouverture s'est retirée avant la lecture de la ferme")
            assertEquals(0, count(nextText), "un texte d'état vide s'affiche avant la lecture")
            gate.complete(Unit)
            passes("la ferme lue, l'ouverture reste") { count(opening) == 0 }
            // Dans la journée, puis sur sa carte.
            assertEquals(2, count(hasText(TANK)))
            assertEquals(1, count(nextText))
        }

    @Test
    fun `une lecture en panne ne bloque pas l'app, et ne montre aucun état vide`() =
        slowApp { _ ->
            tapUntilStill()
            assertEquals(1, count(opening))
            mainClock.advanceTimeBy(BOUND)
            passes("l'ouverture attend sans fin") { count(opening) == 0 }
            assertEquals(1, count(isHeading() and hasText(TODAY)))
            assertEquals(0, count(nextText))
        }

    @Test
    fun `l'ouverture attend aussi que l'accueil sache ou il s'etait arrete`() =
        slowApp(farm = false, slowWelcome = true) { gate ->
            tapUntilStill()
            assertEquals(1, count(opening), "l'ouverture découvre un accueil encore vide")
            gate.complete(Unit)
            passes("l'accueil lu, l'ouverture reste") { count(opening) == 0 }
            assertEquals(1, count(hasText(WELCOME)))
        }

    /** Premier lancement : l'accueil se lit aussitôt, il n'attend jamais la borne. */
    @Test
    fun `sans ferme, un toucher decouvre l'accueil tout de suite`() =
        slowApp(farm = false) { _ ->
            tapUntilStill()
            assertEquals(0, count(opening), "l'accueil attend une ferme qui n'existe pas")
            assertEquals(1, count(hasText(WELCOME)))
        }

    private val opening = hasContentDescription("Pisca")
    private val nextText = hasText("Aucun lot en cours")

    private fun slowApp(
        farm: Boolean = true,
        slowWelcome: Boolean = false,
        play: ComposeUiTest.(CompletableDeferred<Unit>) -> Unit,
    ) {
        val directory = Files.createTempDirectory("pisca")
        val graph = AppGraph(appStorage(directory.toString()))
        val koin = graph.koin.koin
        val gate = CompletableDeferred<Unit>()
        if (farm) {
            runBlocking {
                val created = koin.get<FarmRepository>().create(null, "CM", "Africa/Douala")
                koin.get<TankRepository>().add(created.id, TankDraft(TANK, TankType.Tarp, TankShape.Known(4_000)))
                koin.get<ActiveFarm>().select(created.id)
            }
        }
        val tanks = koin.get<TankRepository>()
        val welcome = koin.get<WelcomeMemory>()
        graph.koin.modules(
            module {
                single<TankRepository> { SlowTanks(tanks, gate) }
                if (slowWelcome) single<WelcomeMemory> { SlowWelcome(welcome, gate) }
            },
        )
        try {
            runDesktopComposeUiTest {
                mainClock.autoAdvance = false
                setContent { App(graph) }
                val first = if (farm) TODAY else WELCOME
                passes("l'app ne démarre pas") { count(opening) == 1 && (slowWelcome || count(isHeading() and hasText(first)) == 1) }
                play(gate)
            }
        } finally {
            graph.koin.close()
            directory.toFile().deleteRecursively()
        }
    }

    /** Un toucher abrège l'ouverture : seule la lecture de la ferme peut encore la retenir. */
    private fun ComposeUiTest.tapUntilStill() {
        onNode(opening).performClick()
        repeat(FRAMES) { step() }
    }

    private fun ComposeUiTest.count(matcher: SemanticsMatcher) =
        onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun ComposeUiTest.passes(
        problem: String,
        condition: () -> Boolean,
    ) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { problem }
            step()
        }
    }

    /** L'horloge de l'ouverture est celle du processus : le temps réel avance avec celui de Compose. */
    private fun ComposeUiTest.step() {
        mainClock.advanceTimeByFrame()
        Thread.sleep(FRAME_MILLIS)
    }

    private class SlowTanks(
        private val tanks: TankRepository,
        private val gate: CompletableDeferred<Unit>,
    ) : TankRepository by tanks {
        override fun observe(farmId: FarmId): Flow<List<Tank>> =
            flow {
                gate.await()
                emitAll(tanks.observe(farmId))
            }
    }

    private class SlowWelcome(
        private val memory: WelcomeMemory,
        private val gate: CompletableDeferred<Unit>,
    ) : WelcomeMemory by memory {
        override suspend fun read(): WelcomeProgress? {
            gate.await()
            return memory.read()
        }
    }

    private companion object {
        const val TANK = "Bac du puits"
        const val TODAY = "Aujourd’hui"
        const val WELCOME = "Bienvenue"
        const val BOUND = 5_000L
        const val TIMEOUT = 20_000L
        const val FRAMES = 60
        const val FRAME_MILLIS = 5L
    }
}
