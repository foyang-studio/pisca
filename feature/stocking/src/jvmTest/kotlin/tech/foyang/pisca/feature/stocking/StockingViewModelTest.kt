package tech.foyang.pisca.feature.stocking

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.BatchRemainder
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.BatchTotals
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.husbandry.Takeover
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.stocking.StockingProblem
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import tech.foyang.pisca.core.testing.FixedClock
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La saisie d'un lot : rien ne se perd, rien ne s'écrit deux fois, et chaque refus a sa réponse à l'écran. */
@OptIn(ExperimentalCoroutinesApi::class)
class StockingViewModelTest {
    private val main = StandardTestDispatcher()
    private val farm = Farm(FarmId.new(), "Ferme", "CM", "Africa/Douala", "clarias-gariepinus", cycleStarted = true)
    private val tank = Tank(TankId.new(), farm.id, "Bac 1", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety)
    private val batches = Batches()
    private val failures = mutableListOf<Throwable>()
    private var readFailure: Exception? = null

    @BeforeTest
    fun setUp() = Dispatchers.setMain(main)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private inner class Batches : BatchRepository {
        val stored = mutableListOf<Batch>()
        val takeovers = mutableListOf<Takeover>()
        var refusal: Exception? = null
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun start(
            farmId: FarmId,
            draft: BatchDraft,
        ): Batch {
            gate?.await()
            refusal?.let { throw it }
            return Batch(BatchId.new(), farmId, draft).also(stored::add)
        }

        override suspend fun takeOver(
            farmId: FarmId,
            takeover: Takeover,
        ): Batch = start(farmId, takeover.batch).also { takeovers += takeover }

        override suspend fun batches(farmId: FarmId): List<Batch> = stored

        override suspend fun close(
            farmId: FarmId,
            batchId: BatchId,
            remainder: BatchRemainder?,
        ): Batch = error("hors de ce test")

        override suspend fun reopen(
            farmId: FarmId,
            batchId: BatchId,
        ): Batch = error("hors de ce test")

        override suspend fun batch(
            farmId: FarmId,
            batchId: BatchId,
        ): Batch? = error("hors de ce test")

        override suspend fun totals(
            farmId: FarmId,
            batchId: BatchId,
        ): BatchTotals? = error("hors de ce test")
    }

    private val open =
        OpenStocking(
            activeFarm =
                object : ActiveFarm {
                    override val state = MutableStateFlow(ActiveFarmState.Selected(farm.id))

                    override suspend fun current() = farm.id

                    override suspend fun select(farmId: FarmId) = Unit
                },
            farms =
                object : FarmRepository {
                    override suspend fun create(
                        name: String?,
                        countryCode: String,
                        timeZone: String,
                    ): Farm = farm

                    override suspend fun farm(farmId: FarmId): Farm = readFailure?.let { throw it } ?: farm

                    override fun observe(farmId: FarmId): Flow<Farm?> = MutableStateFlow(farm)

                    override suspend fun farms(): List<Farm> = listOf(farm)
                },
            tanks =
                object : TankRepository {
                    override suspend fun add(
                        farmId: FarmId,
                        tank: TankDraft,
                    ): Tank = error("hors de ce test")

                    override suspend fun tanks(farmId: FarmId): List<Tank> = listOf(tank)

                    override fun observe(farmId: FarmId): Flow<List<Tank>> = MutableStateFlow(listOf(tank))
                },
            batches = batches,
            packs = EmbeddedFarmPacks(),
            clock = FixedClock(),
        )

    private fun viewModel(tankId: TankId = tank.id) = StockingViewModel(tankId, open, StockTank(batches), failures::add)

    private val StockingViewModel.now get() = state.value

    private fun test(block: suspend TestScope.() -> Unit) = runTest(main) { block() }

    /** Les ressources du pack se lisent hors du fil de test : on attend l'état, pas une horloge. */
    private suspend fun TestScope.ready(viewModel: StockingViewModel): StockingViewModel {
        while (viewModel.now.phase == StockingPhase.Loading) {
            advanceUntilIdle()
            kotlinx.coroutines.withContext(Dispatchers.IO) { kotlinx.coroutines.delay(1) }
        }
        return viewModel
    }

    private fun StockingViewModel.answer() = edit { it.copy(stockedOn = LocalDate(2026, 7, 20), low = 150, high = 200) }

    @Test
    fun `l'accueil a dit qu'un cycle etait en cours - l'ecran part de la, et ne retient rien`() =
        test {
            val model = ready(viewModel())
            assertEquals(StockingPhase.Form, model.now.phase)
            assertTrue(model.now.entry.underWay)
            assertFalse(model.now.unsaved)
            model.answer()
            assertTrue(model.now.unsaved)
            assertEquals(162 + 13, model.now.preview.day)
            assertEquals(emptyList(), model.now.problems)
        }

    @Test
    fun `une premiere tentative montre ce qui manque, puis chaque correction le met a jour`() =
        test {
            val model = ready(viewModel())
            model.submit()
            advanceUntilIdle()
            assertEquals(listOf(StockingProblem.DateMissing, StockingProblem.RangeIncomplete), model.now.problems)
            assertFalse(model.now.saving)
            model.edit { it.copy(headcount = Headcount.Unknown) }
            assertEquals(listOf(StockingProblem.DateMissing), model.now.problems)
            assertEquals(emptyList(), batches.stored)
        }

    @Test
    fun `deux appuis n'enregistrent qu'un lot, et la saisie ne bouge pas pendant ce temps`() =
        test {
            val model = ready(viewModel())
            model.answer()
            val gate = CompletableDeferred<Unit>()
            batches.gate = gate
            model.submit()
            model.submit()
            advanceUntilIdle()
            assertTrue(model.now.saving)
            model.edit { it.copy(low = 1) }
            assertEquals(150, model.now.entry.low)
            gate.complete(Unit)
            advanceUntilIdle()
            assertEquals(StockingPhase.Saved, model.now.phase)
            assertFalse(model.now.unsaved)
            assertEquals(
                150L..200L,
                batches.takeovers
                    .single()
                    .stock
                    ?.range,
            )
            model.submit()
            advanceUntilIdle()
            assertEquals(1, batches.stored.size)
        }

    @Test
    fun `une panne garde les reponses et part au journal, puis un nouvel essai reussit`() =
        test {
            val model = ready(viewModel())
            model.answer()
            batches.refusal = IllegalStateException("disque plein")
            model.submit()
            advanceUntilIdle()
            assertTrue(model.now.saveFailed && !model.now.saving && model.now.unsaved)
            assertEquals(1, failures.size)
            batches.refusal = null
            model.submit()
            advanceUntilIdle()
            assertEquals(StockingPhase.Saved, model.now.phase)
        }

    @Test
    fun `chaque refus a sa reponse, sans aller au journal de plantage`() =
        test {
            suspend fun after(refusal: HusbandryRefusal): StockingUiState {
                batches.refusal = HusbandryRefusedException(refusal)
                val model = ready(viewModel())
                model.answer()
                model.submit()
                advanceUntilIdle()
                return model.now
            }
            assertEquals(StockingPhase.Occupied, after(HusbandryRefusal.TankOccupied).phase)
            assertEquals(StockingPhase.Missing, after(HusbandryRefusal.TankArchived).phase)
            assertEquals(StockingPhase.Missing, after(HusbandryRefusal.UnknownTank).phase)
            assertEquals(listOf(StockingProblem.DateInFuture), after(HusbandryRefusal.InTheFuture).problems)
            assertEquals(emptyList(), failures)
        }

    @Test
    fun `un bac inconnu ou deja pris ne montre pas de formulaire`() =
        test {
            assertEquals(StockingPhase.Missing, ready(viewModel(TankId.new())).now.phase)
            batches.stored += Batch(BatchId.new(), farm.id, BatchDraft(tank.id, LocalDate(2026, 7, 20)))
            assertEquals(StockingPhase.Occupied, ready(viewModel()).now.phase)
            batches.stored.replaceAll { it.copy(closedOn = LocalDate(2026, 12, 1)) }
            assertEquals(StockingPhase.Form, ready(viewModel()).now.phase)
        }

    @Test
    fun `une ferme illisible se relit`() =
        test {
            readFailure = IllegalStateException("base occupée")
            val model = ready(viewModel())
            assertEquals(StockingPhase.Unreadable, model.now.phase)
            assertEquals(1, failures.size)
            readFailure = null
            model.retry()
            assertEquals(StockingPhase.Form, ready(model).now.phase)
        }
}
