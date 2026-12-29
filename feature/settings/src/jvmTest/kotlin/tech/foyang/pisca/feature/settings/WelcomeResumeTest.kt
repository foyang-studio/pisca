package tech.foyang.pisca.feature.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.welcome.WelcomeStep
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** L'accueil coupé en route reprend à la même question, avec ses réponses (ENF-2.5). Un ViewModel neuf : l'app a été fermée. */
@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeResumeTest {
    private class Memory : WelcomeMemory {
        var left: WelcomeProgress? = null
        val written = mutableListOf<WelcomeProgress>()
        var reading = CompletableDeferred(Unit)
        var writing = CompletableDeferred(Unit)
        var forgetting = CompletableDeferred(Unit)

        override suspend fun read(): WelcomeProgress? {
            reading.await()
            return left
        }

        override suspend fun keep(progress: WelcomeProgress) {
            written += progress
            writing.await()
            left = progress
        }

        override suspend fun forget() {
            forgetting.await()
            left = null
        }
    }

    private val memory = Memory()
    private var broken = false
    private var creation = CompletableDeferred(Unit)
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS"))

            override suspend fun species() = listOf(SpeciesChoice("clarias", mapOf("fr" to "Silure"), provisional = false))
        }

    private fun launchApp() =
        WelcomeViewModel(
            catalog,
            CompleteWelcome(setup = {
                check(!broken) { "disque plein" }
                creation.await()
                Farm(FarmId.new(), it.name, it.countryCode, it.timeZone, it.speciesId)
            }),
            memory,
        )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `la meme question, les memes reponses, le bac a moitie mesure`() {
        with(launchApp()) {
            setFarmName("Ferme Essai")
            next(TANK)
            setCycleStarted(true)
            next(TANK)
            changeTanks { listOf(half) }
        }
        val state = launchApp().state.value
        assertEquals("Ferme Essai", state.farmName)
        assertEquals(true, state.cycleStarted)
        assertEquals(WelcomeStep.Tank, state.step)
        assertEquals(listOf(half), state.tanks)
    }

    @Test
    fun `la ferme creee, rien ne reste a reprendre`() {
        with(launchApp()) {
            newTank(TANK)
            changeTanks { listOf(whole) }
            submit()
        }
        assertNull(memory.left)
    }

    @Test
    fun `un enregistrement qui echoue garde l'accueil pour apres une coupure`() {
        broken = true
        with(launchApp()) {
            changeTanks { listOf(whole) }
            submit()
            setFarmName("Ferme Essai")
        }
        val state = launchApp().state.value
        assertEquals(listOf(whole), state.tanks)
        assertEquals("Ferme Essai", state.farmName)
    }

    @Test
    fun `une memoire lente n'efface pas ce qui est deja ecrit`() {
        memory.left = WelcomeProgress(farmName = "Ancien nom")
        memory.reading = CompletableDeferred()
        val viewModel = launchApp()
        viewModel.setFarmName("Nouveau nom")
        memory.reading.complete(Unit)
        assertEquals("Nouveau nom", viewModel.state.value.farmName)
        assertEquals("Nouveau nom", memory.left?.farmName)
    }

    @Test
    fun `rien ne s'ecrit avant d'avoir lu ce qui restait`() {
        memory.left = WelcomeProgress(farmName = "Ferme Essai")
        memory.reading = CompletableDeferred()
        launchApp()
        assertEquals(emptyList(), memory.written)
    }

    @Test
    fun `pendant l'enregistrement, plus rien ne s'ecrit`() {
        val viewModel = launchApp()
        viewModel.changeTanks { listOf(whole) }
        memory.writing = CompletableDeferred()
        creation = CompletableDeferred()
        viewModel.setFarmName("Ferme")
        // Le stockage écrit encore « Ferme » quand la suite est tapée, puis envoyée.
        viewModel.setFarmName("Ferme Essai")
        viewModel.submit()
        memory.writing.complete(Unit)
        assertEquals("Ferme", memory.written.last().farmName)
        creation.complete(Unit)
        assertNull(memory.left)
    }

    @Test
    fun `l'oubli va au bout meme si l'ecran se ferme`() {
        memory.forgetting = CompletableDeferred()
        val viewModel = launchApp()
        viewModel.changeTanks { listOf(whole) }
        viewModel.submit()
        viewModel.viewModelScope.cancel()
        memory.forgetting.complete(Unit)
        assertNull(memory.left)
    }

    @Test
    fun `un bac rouvert depuis la fin y ramene encore apres la reprise`() {
        memory.left = WelcomeProgress(tanks = listOf(whole), step = "Tank", revisitingTank = true)
        val viewModel = launchApp()
        viewModel.back()
        assertEquals(WelcomeStep.Ready, viewModel.state.value.step)
    }

    @Test
    fun `une question, un bac, un pays ou une espece disparus ne bloquent pas la reprise`() {
        val gone = WelcomeProgress(farmName = "Ferme Essai", countryCode = "XX", speciesId = "tilapia", step = "Tank", tankIndex = 3)
        for (left in listOf(gone, gone.copy(step = "Boat"))) {
            memory.left = left
            val state = launchApp().state.value
            assertEquals("Ferme Essai", state.farmName)
            assertEquals("CM", state.countryCode)
            assertEquals("clarias", state.speciesId)
            assertEquals(WelcomeStep.Farm, state.step)
            assertEquals(0, state.tankIndex)
        }
    }

    private companion object {
        const val TANK = "Bac 1"
        val half = TankDraft("Bac du puits", TankType.Tarp, TankShape.Round(300, 0))
        val whole = TankDraft("Bac du puits", TankType.Tarp, TankShape.Round(300, 100))
    }
}
