package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import tech.foyang.pisca.feature.settings.welcome.addTank
import tech.foyang.pisca.feature.settings.welcome.removeTank
import tech.foyang.pisca.feature.settings.welcome.replaceTank
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Le ViewModel de l'accueil, sur le vrai cas d'usage. L'enregistrement en base et la porte de l'app
 * sont éprouvés sans doublure par `WelcomeChainTest` (core:data) ; ici, seul l'enchaînement de l'écran.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {
    private val cameroon = CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS")
    private val clarias = SpeciesChoice("clarias-gariepinus", mapOf("fr" to "Silure africain (Clarias)"), provisional = false)
    private val hybrid = SpeciesChoice("hybride", mapOf("fr" to "Hybride"), provisional = true)
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(cameroon)

            override suspend fun species() = listOf(clarias, hybrid)
        }
    private val saved = mutableListOf<FarmDraft>()
    private val farmId = FarmId.new()

    /** Pannes à jouer avant de réussir : une panne du stockage, telle que `core:data` la lèverait. */
    private var failuresLeft = 0
    private val complete =
        CompleteWelcome(
            setup = { draft ->
                if (failuresLeft > 0) {
                    failuresLeft--
                    error("disque plein")
                }
                saved += draft
                Farm(farmId, draft.name, draft.countryCode, draft.timeZone, draft.speciesId)
            },
        )
    private val tank = TankDraft("Bac A", TankType.Tarp, TankShape.Rectangular(200, 200, 100))

    @BeforeTest
    fun main() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `chaque question a sa reponse par defaut (CA-01_1)`() =
        runTest {
            val state = WelcomeViewModel(catalog, complete, WelcomeMemory.None).state.value
            assertEquals("CM", state.countryCode)
            assertEquals("clarias-gariepinus", state.speciesId)
            assertFalse(state.cycleStarted)
            assertNull(state.measuringBoxGrams)
            assertEquals("", state.farmName)
            assertTrue(state.problems.isEmpty())
        }

    @Test
    fun `une espece provisoire est signalee (CA-01_4)`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None)
            vm.selectSpecies("hybride")
            assertEquals(
                true,
                vm.state.value.selectedSpecies
                    ?.provisional,
            )
            vm.selectSpecies("inconnue")
            assertEquals("hybride", vm.state.value.speciesId)
        }

    @Test
    fun `un nom de 60 caracteres passe, un nom de 61 donne un message et reste entier (CA-01_1)`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None)
            vm.addTank(tank)

            val tooLong = "x".repeat(61)
            vm.setFarmName(tooLong)
            vm.submit()
            assertEquals(listOf<WelcomeProblem>(WelcomeProblem.FarmNameTooLong), vm.state.value.problems)
            assertEquals(tooLong, vm.state.value.farmName)
            assertTrue(saved.isEmpty())

            val longest = "x".repeat(60)
            vm.setFarmName(longest)
            assertTrue(
                vm.state.value.problems
                    .isEmpty(),
            )
            vm.submit()
            assertEquals(listOf<String?>(longest), saved.map { it.name })
        }

    @Test
    fun `les problemes s'affichent apres une tentative, puis suivent les corrections`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None)
            vm.addTank(tank.copy(shape = TankShape.Round(0, 100)))
            assertTrue(
                vm.state.value.problems
                    .isEmpty(),
            )

            vm.setFarmName("x".repeat(61))
            vm.submit()
            assertEquals(
                listOf(WelcomeProblem.FarmNameTooLong, WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive))),
                vm.state.value.problems,
            )
            assertTrue(saved.isEmpty())

            vm.setFarmName("")
            assertEquals(listOf(WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive))), vm.state.value.problems)
            vm.replaceTank(0, tank)
            assertTrue(
                vm.state.value.problems
                    .isEmpty(),
            )
            vm.removeTank(0)
            assertEquals(listOf(WelcomeProblem.NoTank), vm.state.value.problems)
        }

    @Test
    fun `l'accueil complet est enregistre une fois`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None)
            vm.setFarmName("  Audrey Aqua Fish ")
            vm.setCycleStarted(true)
            vm.setMeasuringBox(180)
            vm.addTank(tank)
            vm.submit()

            assertEquals(farmId, vm.state.value.completed)
            assertEquals(
                listOf(FarmDraft("Audrey Aqua Fish", "CM", "Africa/Douala", "clarias-gariepinus", true, 180, listOf(tank))),
                saved,
            )
        }

    @Test
    fun `le nom de la ferme se laisse vide (CA-01_1)`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None)
            vm.setFarmName("   ")
            vm.addTank(tank)
            vm.submit()

            assertEquals(farmId, vm.state.value.completed)
            assertNull(saved.single().name)
        }

    @Test
    fun `un enregistrement rate ne bloque pas l'ecran, et un second essai passe`() =
        runTest {
            val reported = mutableListOf<Throwable>()
            val vm = WelcomeViewModel(catalog, complete, WelcomeMemory.None, onSaveFailure = { reported += it })
            vm.addTank(tank)
            failuresLeft = 1

            vm.submit()
            val failed = vm.state.value
            assertTrue(failed.saveFailed)
            assertFalse(failed.saving)
            assertNull(failed.completed)
            assertEquals(listOf(tank), failed.tanks)
            assertTrue(saved.isEmpty())
            assertEquals(listOf("disque plein"), reported.map { it.message })

            vm.submit()
            assertFalse(vm.state.value.saveFailed)
            assertEquals(farmId, vm.state.value.completed)
            assertEquals(1, saved.size)
        }
}
