package tech.foyang.pisca.feature.bacs.feeding

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.domain.feeding.OpenFeeding
import tech.foyang.pisca.core.domain.feeding.SaveFeeding
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import tech.foyang.pisca.core.testing.FixedClock
import tech.foyang.pisca.feature.bacs.untouched
import java.lang.reflect.Proxy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Le réglage de la méthode : rien ne se perd, rien ne s'écrit deux fois, et chaque refus a sa réponse à l'écran. */
@OptIn(ExperimentalCoroutinesApi::class)
class FeedingViewModelTest {
    private val main = StandardTestDispatcher()
    private val failures = mutableListOf<Throwable>()
    private val settings = Settings()
    private var farm = Farm(FarmId.new(), "Ferme", "CM", "Africa/Douala", "clarias-gariepinus")
    private val tank = Tank(TankId.new(), farm.id, "Bac 1", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(main)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private class Settings : TankFeedingSettings {
        val saved = mutableListOf<Pair<FeedingMode, FeedingChoices>>()
        var failure: Exception? = null
        var unreadable = false
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun choices(
            farmId: FarmId,
            tankId: TankId,
        ): FeedingChoices = if (unreadable) error("base illisible") else FeedingChoices()

        override suspend fun save(
            farmId: FarmId,
            tankId: TankId,
            mode: FeedingMode,
            choices: FeedingChoices,
        ) {
            gate?.await()
            failure?.let { throw it }
            saved += mode to choices
        }
    }

    /** Aucun lot, aucune unité : toute lecture rend une liste vide. */
    private inline fun <reified T> empty(): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, _, _ -> emptyList<Any>() } as T

    private fun viewModel(tankId: TankId = tank.id): FeedingViewModel {
        val active =
            object : ActiveFarm {
                override val state = MutableStateFlow(ActiveFarmState.Loading)

                override suspend fun current() = farm.id

                override suspend fun select(farmId: FarmId) = Unit
            }
        val farms =
            object : FarmRepository by untouched<FarmRepository>() {
                override suspend fun farm(farmId: FarmId): Farm = farm
            }
        val tanks =
            object : TankRepository {
                override suspend fun add(
                    farmId: FarmId,
                    tank: TankDraft,
                ): Tank = error("hors de ce test")

                override suspend fun tanks(farmId: FarmId): List<Tank> = listOf(tank)

                override fun observe(farmId: FarmId): Flow<List<Tank>> = MutableStateFlow(listOf(tank))
            }
        val packs = EmbeddedFarmPacks()
        val read = ReadTanks(active, farms, tanks, ReadCurrentBatches(empty<BatchRepository>(), untouched(), packs, FixedClock()))
        return FeedingViewModel(
            tankId,
            OpenFeeding(read, farms, settings, empty<FeedingUnits>(), packs),
            SaveFeeding(settings),
            failures::add,
        )
    }

    private val FeedingViewModel.now get() = state.value

    private fun test(block: suspend TestScope.() -> Unit) = runTest(main) { block() }

    /** Les ressources du pack se lisent hors du fil de test : on attend l'état, pas une horloge. */
    private suspend fun TestScope.ready(viewModel: FeedingViewModel): FeedingViewModel {
        while (viewModel.now.phase == FeedingPhase.Loading) {
            advanceUntilIdle()
            withContext(Dispatchers.IO) { delay(1) }
        }
        return viewModel
    }

    @Test
    fun `la proposition ne retient rien, un changement oui, et y revenir ne retient plus`() =
        test {
            val model = ready(viewModel())
            assertFalse(model.now.unsaved)
            model.choose(FeedingMode.Calculated)
            assertTrue(model.now.unsaved)
            model.choose(FeedingMode.Satiety)
            assertFalse(model.now.unsaved)
        }

    @Test
    fun `un premier essai montre ce qui manque, puis chaque correction le met a jour`() =
        test {
            val model = ready(viewModel())
            model.choose(FeedingMode.OwnPercent)
            assertEquals(emptySet(), model.now.problems)
            model.submit()
            advanceUntilIdle()
            assertEquals(setOf(FeedingProblem.PercentMissing), model.now.problems)
            model.edit { it.copy(percentHundredths = 250) }
            assertEquals(emptySet(), model.now.problems)
            assertEquals(emptyList(), settings.saved)
            model.submit()
            advanceUntilIdle()
            assertEquals(FeedingPhase.Saved, model.now.phase)
            assertEquals(listOf(FeedingMode.OwnPercent to 2.5), settings.saved.map { (mode, choices) -> mode to choices.ownPct })
        }

    @Test
    fun `deux appuis n'enregistrent qu'une fois, et la saisie ne bouge pas pendant ce temps`() =
        test {
            val model = ready(viewModel())
            val gate = CompletableDeferred<Unit>()
            settings.gate = gate
            model.submit()
            model.submit()
            advanceUntilIdle()
            model.choose(FeedingMode.Calculated)
            assertEquals(FeedingMode.Satiety, model.now.entry.mode)
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(1, settings.saved.size)
        }

    @Test
    fun `une panne garde les reponses et se reessaie, un bac retire le dit`() =
        test {
            val model = ready(viewModel())
            model.choose(FeedingMode.Calculated)
            settings.failure = IllegalStateException("disque plein")
            model.submit()
            advanceUntilIdle()
            assertTrue(model.now.saveFailed)
            assertEquals(FeedingMode.Calculated, model.now.entry.mode)
            assertEquals(1, failures.size)
            settings.failure = HusbandryRefusedException(HusbandryRefusal.TankArchived)
            model.submit()
            advanceUntilIdle()
            assertEquals(FeedingPhase.Missing, model.now.phase)
            assertEquals(1, failures.size)
        }

    @Test
    fun `une lecture ratee se reessaie`() =
        test {
            settings.unreadable = true
            val model = ready(viewModel())
            assertEquals(FeedingPhase.Unreadable, model.now.phase)
            assertEquals(1, failures.size)
            settings.unreadable = false
            model.retry()
            assertEquals(FeedingPhase.Form, ready(model).now.phase)
        }

    @Test
    fun `un bac inconnu et une espece sans modele ont chacun leur reponse`() =
        test {
            assertEquals(FeedingPhase.Missing, ready(viewModel(TankId.new())).now.phase)
            farm = farm.copy(speciesId = "inconnue")
            assertEquals(FeedingPhase.NoModel, ready(viewModel()).now.phase)
        }
}
