package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.meal
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days

/** Ce que lisent la liste des bacs et leur fiche, sur une vraie base et le vrai pack. */
class ReadTanksTest {
    private val base = TestBase()
    private var active: FarmId? = null
    private val readTanks =
        ReadTanks(
            object : ActiveFarm {
                override val state: StateFlow<ActiveFarmState> = MutableStateFlow(ActiveFarmState.Loading)

                override suspend fun current(): FarmId? = active

                override suspend fun select(farmId: FarmId) = Unit
            },
            base.farms,
            base.tanks,
            ReadCurrentBatches(base.batches, base.journal, EmbeddedFarmPacks(), base.clock),
        )
    private val readSheet = ReadTankSheet(readTanks, base.journal, base.feeding, base.units)

    private val drafts = listOf("Bac 1", "Bac 2").map { TankDraft(it, TankType.Tarp, TankShape.Known(4_000)) }

    private suspend fun farm(): Farm =
        base.setup
            .complete(FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", false, null, drafts))
            .also { active = it.id }

    private suspend fun Farm.tank(name: String): Tank = base.tanks.tanks(id).single { it.name == name }

    private suspend fun Tank.start(count: Long? = 300) = base.batches.start(farmId, BatchDraft(id, LocalDate(2027, 1, 1), count))

    @Test
    fun `chaque bac a son lot en cours, son jour et son effectif`() =
        runTest {
            val farm = farm()
            val batch = farm.tank("Bac 1").start()
            base.journal.record(farm.id, batch.id, HusbandryEntry.Deaths(20))
            val (first, second) = readTanks()
            assertEquals(listOf("Bac 1", "Bac 2"), listOf(first.tank.name, second.tank.name))
            val current = assertNotNull(first.current)
            assertEquals(10, current.day)
            assertEquals(TODAY, current.today)
            assertEquals("Silure africain (Clarias)", current.speciesNames["fr"])
            assertEquals(280, (current.stock as StockReading.Known).estimate.fish.value)
            assertNull(second.current)
        }

    @Test
    fun `un lot cloture libere son bac, et le lot suivant est le seul montre`() =
        runTest {
            val farm = farm()
            val tank = farm.tank("Bac 1")
            base.batches.close(farm.id, tank.start().id)
            assertNull(readTanks().first().current)
            val next = tank.start(100)
            val shown = readTanks().first().current
            assertEquals(next.id, shown?.batch?.id)
        }

    @Test
    fun `sans ferme active, ou sans modele de l'espece, rien n'est invente`() =
        runTest {
            assertEquals(emptyList(), readTanks())
            val farm = base.farms.create("Ferme sans espèce", "CM", "Africa/Douala")
            active = farm.id
            base.tanks.add(farm.id, drafts.first()).start()
            val current = assertNotNull(readTanks().first().current)
            assertNull(current.stock)
            assertEquals(emptyMap(), current.speciesNames)
        }

    /** Un téléphone remis à une date passée ouvre quand même Bacs. */
    @Test
    fun `une horloge reculee avant la mise en bac se lit au jour zero`() =
        runTest {
            farm().tank("Bac 1").start()
            base.clock.advance((-30).days)
            assertEquals(0, readTanks().first().current?.day)
        }

    @Test
    fun `la fiche montre les evenements qui comptent, le plus recent d'abord`() =
        runTest {
            val farm = farm()
            val tank = farm.tank("Bac 1")
            val batch = tank.start()
            val deaths = HusbandryEntry.Deaths(3)
            val fed = meal(FeedQuantity.Grams(300))
            base.journal.record(farm.id, batch.id, deaths)
            val wrong = base.journal.record(farm.id, batch.id, HusbandryEntry.Count(5))
            base.journal.reverse(farm.id, batch.id, wrong)
            val served = base.journal.record(farm.id, batch.id, fed)
            base.journal.record(farm.id, batch.id, HusbandryEntry.Appetite(served.id, Appetite.AteFast))
            val sheet = assertNotNull(readSheet(tank.id))
            assertEquals(listOf(fed, deaths), sheet.events.map { it.entry })
            val current = sheet.overview.current
            assertEquals(batch.id, current?.batch?.id)
            assertEquals(emptyList(), assertNotNull(readSheet(farm.tank("Bac 2").id)).events)
            assertNull(readSheet(TankId.new()))
        }

    @Test
    fun `le bac d'une autre ferme n'a pas de fiche ici`() =
        runTest {
            val elsewhere = farm().tank("Bac 1")
            assertNotNull(readSheet(elsewhere.id))
            farm()
            assertNull(readSheet(elsewhere.id))
        }
}
