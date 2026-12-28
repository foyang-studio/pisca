package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.CorrectFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.farm.ReadFarmDraft
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.farm.FarmSettingsViewModel
import tech.foyang.pisca.feature.settings.welcome.addTank
import tech.foyang.pisca.feature.settings.welcome.removeTank
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * L'enchaînement de l'écran Ferme, sur les vrais cas d'usage et une ferme en mémoire. L'écriture en base est
 * éprouvée sans doublure par `CorrectFarmChainTest` (core:data).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FarmSettingsViewModelTest {
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() =
                listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS"), CountryChoice("KE", "KES", "en", "Africa/Nairobi", "TOT"))

            override suspend fun species() = listOf(SpeciesChoice("clarias-gariepinus", mapOf("fr" to "Silure"), provisional = false))
        }

    private val farmId = FarmId.new()
    private var farm: Farm? = Farm(farmId, "Ferme Mbouda", "CM", "Africa/Douala", "clarias-gariepinus", cycleStarted = false)
    private var tanks = listOf(tank("Bac 1"))
    private var failure: Exception? = null
    private var saves = 0

    /** Retient l'enregistrement tant qu'il n'est pas ouvert. */
    private var gate: CompletableDeferred<Unit>? = null

    /** Panne des lectures, après l'ouverture de l'écran. */
    private var unreadable = false

    private fun tank(name: String) = TankDraft(name, TankType.Tarp, TankShape.Known(4_000)).saved()

    private fun TankDraft.saved() = Tank(id ?: TankId.new(), farmId, name, type, shape, TankRules.liters(shape), feedingMode)

    private val active =
        object : ActiveFarm {
            override val state = MutableStateFlow(ActiveFarmState.Loading)

            override suspend fun current() = farm?.id

            override suspend fun select(farmId: FarmId) = Unit
        }
    private val farms =
        object : FarmRepository {
            override suspend fun create(
                name: String?,
                countryCode: String,
                timeZone: String,
            ): Farm = error("inutile ici")

            override suspend fun farm(farmId: FarmId) = if (unreadable) error("base illisible") else farm

            override fun observe(farmId: FarmId): Flow<Farm?> = flowOf(farm)

            override suspend fun farms() = listOfNotNull(farm)
        }
    private val tankRepository =
        object : TankRepository {
            override suspend fun add(
                farmId: FarmId,
                tank: TankDraft,
            ): Tank = error("inutile ici")

            override suspend fun tanks(farmId: FarmId) = tanks

            override fun observe(farmId: FarmId): Flow<List<Tank>> = flowOf(tanks)
        }

    private suspend fun save(draft: FarmDraft): FarmDraft {
        gate?.await()
        failure?.let { throw it }
        saves++
        farm = Farm(farmId, draft.name, draft.countryCode, draft.timeZone, draft.speciesId, draft.cycleStarted, draft.measuringBoxGrams)
        tanks = draft.tanks.map { it.saved() }
        return draft.copy(tanks = draft.tanks.zip(tanks) { given, tank -> given.copy(id = tank.id) })
    }

    private fun viewModel(onFailure: (Throwable) -> Unit = {}) =
        FarmSettingsViewModel(
            catalog,
            ReadFarmDraft(active, farms, tankRepository),
            CorrectFarm(active) { _, draft -> save(draft) },
            onFailure,
        )

    @BeforeTest
    fun main() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `l'ecran s'ouvre sur les reponses enregistrees, sans correction en attente`() =
        runTest {
            val state = viewModel().state.value
            assertEquals("Ferme Mbouda", state.farmName)
            assertEquals(tanks.map { it.id }, state.tanks.map { it.id })
            assertFalse(state.changed)
        }

    @Test
    fun `une correction attend, s'enregistre, et un bac neuf n'est jamais cree deux fois`() =
        runTest {
            val vm = viewModel()
            vm.addTank(TankDraft("Bac neuf", TankType.Pond, TankShape.Known(2_000)))
            assertTrue(vm.state.value.changed)

            vm.submit()
            assertTrue(vm.state.value.saved)
            assertFalse(vm.state.value.changed)
            val created = tanks.map { it.id }
            assertEquals(
                created,
                vm.state.value.tanks
                    .map { it.id },
            )

            vm.setFarmName("Autre nom")
            assertFalse(vm.state.value.saved)
            vm.submit()
            assertEquals(created, tanks.map { it.id })
            assertEquals("Autre nom", farm?.name)
        }

    @Test
    fun `changer de pays montre d'abord ce qui change, et ne vaut qu'une fois accepte`() =
        runTest {
            val vm = viewModel()
            vm.selectCountry("KE")
            assertEquals(
                "KE",
                vm.state.value.pendingCountry
                    ?.code,
            )
            assertEquals("CM", vm.state.value.countryCode)
            assertFalse(vm.state.value.changed)

            vm.answerCountry(accepted = false)
            assertNull(vm.state.value.pendingCountry)
            assertEquals("CM", vm.state.value.countryCode)

            vm.selectCountry("KE")
            vm.answerCountry(accepted = true)
            vm.submit()
            assertEquals("KE" to "Africa/Nairobi", farm?.let { it.countryCode to it.timeZone })
        }

    @Test
    fun `les regles de l'accueil valent ici, et une panne garde la saisie`() =
        runTest {
            val failures = mutableListOf<Throwable>()
            val vm = viewModel(failures::add)
            vm.removeTank(0)
            vm.submit()
            assertEquals(listOf<WelcomeProblem>(WelcomeProblem.NoTank), vm.state.value.problems)
            assertEquals(0, saves)

            vm.addTank(TankDraft("Bac B", TankType.Tarp, TankShape.Known(1_000)))
            failure = IllegalStateException("disque plein")
            vm.submit()
            assertTrue(vm.state.value.saveFailed)
            assertEquals(
                "Bac B",
                vm.state.value.tanks
                    .single()
                    .name,
            )
            assertEquals(1, failures.size)
        }

    @Test
    fun `sans ferme, l'ecran le dit au lieu de proposer un formulaire vide`() =
        runTest {
            farm = null
            val state = viewModel().state.value
            assertTrue(state.missing)
            assertNull(state.initial)
        }

    @Test
    fun `une base illisible juste apres l'enregistrement ne cree pas le bac neuf deux fois`() =
        runTest {
            val vm = viewModel()
            vm.addTank(TankDraft("Bac neuf", TankType.Pond, TankShape.Known(2_000)))
            unreadable = true
            vm.submit()
            assertTrue(vm.state.value.saved)
            assertFalse(vm.state.value.saveFailed)
            assertEquals(
                tanks.map { it.id },
                vm.state.value.tanks
                    .map { it.id },
            )
        }

    @Test
    fun `pendant l'enregistrement, la saisie ne bouge pas et un second appui n'enregistre rien de plus`() =
        runTest {
            val opened = CompletableDeferred<Unit>()
            gate = opened
            val vm = viewModel()
            vm.setFarmName("Ferme du puits")
            vm.submit()
            vm.submit()
            vm.setFarmName("Trop tard")
            assertEquals("Ferme du puits", vm.state.value.farmName)

            opened.complete(Unit)
            assertEquals(1, saves)
            assertEquals("Ferme du puits", farm?.name)
        }
}
