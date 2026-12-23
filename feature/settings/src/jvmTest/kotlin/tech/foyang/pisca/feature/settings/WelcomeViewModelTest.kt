package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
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
    private val cameroon = CountryChoice("CM", "XAF", "fr", "Africa/Douala")
    private val clarias = SpeciesChoice("clarias-gariepinus", mapOf("fr" to "Silure africain (Clarias)"), provisional = false)
    private val hybrid = SpeciesChoice("hybride", mapOf("fr" to "Hybride"), provisional = true)
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(cameroon)

            override suspend fun species() = listOf(clarias, hybrid)
        }
    private val saved = mutableListOf<FarmDraft>()
    private val selected = mutableListOf<FarmId>()
    private val farmId = FarmId.new()
    private val active =
        object : ActiveFarm {
            override val state: StateFlow<ActiveFarmState> = MutableStateFlow(ActiveFarmState.None)

            override suspend fun current(): FarmId? = selected.lastOrNull()

            override suspend fun select(farmId: FarmId) {
                selected += farmId
            }
        }
    private val complete =
        CompleteWelcome(
            setup = { draft ->
                saved += draft.also { }
                Farm(farmId, draft.name, draft.countryCode, draft.timeZone, draft.speciesId)
            },
            activeFarm = active,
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
            val state = WelcomeViewModel(catalog, complete).state.value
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
            val vm = WelcomeViewModel(catalog, complete)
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
    fun `les problemes s'affichent apres une tentative, puis suivent les corrections`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete)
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
    fun `l'accueil complet enregistre une fois et rend la ferme active`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete)
            vm.setFarmName("  Audrey Aqua Fish ")
            vm.setCycleStarted(true)
            vm.setMeasuringBox(180)
            vm.addTank(tank)
            vm.submit()

            assertEquals(farmId, vm.state.value.completed)
            assertEquals(listOf(farmId), selected)
            assertEquals(
                listOf(FarmDraft("Audrey Aqua Fish", "CM", "Africa/Douala", "clarias-gariepinus", true, 180, listOf(tank))),
                saved,
            )
        }

    @Test
    fun `le nom de la ferme se laisse vide (CA-01_1)`() =
        runTest {
            val vm = WelcomeViewModel(catalog, complete)
            vm.setFarmName("   ")
            vm.addTank(tank)
            vm.submit()

            assertEquals(farmId, vm.state.value.completed)
            assertNull(saved.single().name)
        }
}
