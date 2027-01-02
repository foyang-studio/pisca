package tech.foyang.pisca.core.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.TODAY
import tech.foyang.pisca.core.data.HusbandryFixture.Companion.assertRefused
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** De la saisie au journal, sur une vraie base et le vrai pack : ce que l'écran a annoncé est ce que l'app relit. */
class StockingChainTest {
    private val base = TestBase()
    private val save = StockTank(base.batches)

    private fun open(farmId: FarmId) = OpenStocking(Active(farmId), base.farms, base.tanks, base.batches, EmbeddedFarmPacks(), base.clock)

    private class Active(
        private val id: FarmId,
    ) : ActiveFarm {
        override val state: StateFlow<ActiveFarmState> = MutableStateFlow(ActiveFarmState.Loading)

        override suspend fun current(): FarmId = id

        override suspend fun select(farmId: FarmId) = Unit
    }

    private suspend fun desk(): StockingDesk {
        val tank = TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000))
        val farm = base.setup.complete(FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", true, null, listOf(tank))).id
        return assertNotNull(
            open(farm)(
                base.tanks
                    .tanks(farm)
                    .single()
                    .id,
            ),
        )
    }

    private val approximate =
        StockingEntry(
            underWay = true,
            stockedOn = LocalDate(2026, 7, 20),
            low = 150,
            high = 200,
            meanWeightG = 600,
            deaths = 22,
            soldWeightG = 24_000,
            soldTotal = 48_000,
            feedBags = 9,
            bagPrice = 19_500,
        )

    @Test
    fun `le bac s'ouvre avec le jour, la devise, l'espèce et le cycle de la ferme`() =
        runTest {
            val desk = desk()
            assertEquals(TODAY, desk.today)
            assertEquals(CurrencyCode.XAF, desk.currency)
            assertEquals("Silure africain (Clarias)", desk.species?.names?.get("fr"))
            assertEquals(10.0, desk.species?.stockingWeightG?.value)
            assertTrue(desk.underWay)
            assertFalse(desk.occupied)
            assertNull(open(desk.tank.farmId)(TankId.new()))
        }

    @Test
    fun `l'effectif annoncé est celui que l'app relit, dans les trois façons de le dire`() =
        runTest {
            listOf(
                approximate,
                approximate.copy(headcount = Headcount.Unknown),
                approximate.copy(headcount = Headcount.FromStart, stockedCount = 300, soldCount = 40),
                StockingEntry(underWay = false, stockedOn = LocalDate(2027, 1, 1), stockedCount = 300),
            ).forEach { entry ->
                val desk = desk()
                val announced = desk.preview(entry).stock
                val batch = save(desk, entry)
                val farm = assertNotNull(base.farms.farm(desk.tank.farmId))
                with(HusbandryFixture(base, farm, desk.tank)) { assertEquals(announced, batch.stock(), "$entry") }
                assertTrue(assertNotNull(open(farm.id)(desk.tank.id)).occupied)
            }
        }

    @Test
    fun `une reprise écrit ses événements d'ouverture, et rien de ce qui n'a pas été dit`() =
        runTest {
            val desk = desk()
            val batch = save(desk, approximate)
            assertEquals(BatchDraft(desk.tank.id, LocalDate(2026, 7, 20)), batch.details)
            val events = base.journal.events(batch.farmId, batch.id)
            assertEquals(setOf(RecordSource.Takeover), events.map { it.source }.toSet())
            assertEquals(
                setOf(
                    HusbandryEntry.Deaths(22),
                    HusbandryEntry.Sale(null, 24_000, Money(48_000, CurrencyCode.XAF)),
                    HusbandryEntry.OpeningCosts(9, Money(19_500, CurrencyCode.XAF), Money(0, CurrencyCode.XAF)),
                    HusbandryEntry.StockDeclared(150L..200L),
                ),
                events.map { it.entry }.filterNot { it is HusbandryEntry.Weighing }.toSet(),
            )
            assertEquals(5, events.size)
        }

    @Test
    fun `« je ne sais pas » seul s'enregistre, sans morts, ni vente, ni dépense`() =
        runTest {
            val desk = desk()
            val entry =
                StockingEntry(
                    underWay = true,
                    stockedOn = TODAY,
                    headcount = Headcount.Unknown,
                    deaths = 0,
                    soldCount = 0,
                    feedBags = 0,
                )
            val batch = save(desk, entry)
            assertEquals(
                listOf<HusbandryEntry>(HusbandryEntry.StockDeclared(null)),
                base.journal.events(batch.farmId, batch.id).map { it.entry },
            )
        }

    @Test
    fun `un lot neuf garde ses réponses, et ignore les totaux d'une reprise`() =
        runTest {
            val desk = desk()
            val entry = approximate.copy(underWay = false, stockedCount = 300, stockedWeightG = 12, unitPrice = 150, targetWeightG = 500)
            val batch = save(desk, entry)
            val expected = BatchDraft(desk.tank.id, LocalDate(2026, 7, 20), 300, 12, Money(150, CurrencyCode.XAF), 500)
            assertEquals(expected, batch.details)
            assertEquals(emptyList(), base.journal.events(batch.farmId, batch.id))
        }

    @Test
    fun `une saisie à corriger n'écrit rien, un bac pris entre-temps non plus`() =
        runTest {
            val desk = desk()
            assertFailsWith<IllegalArgumentException> { save(desk, desk.blank()) }
            assertEquals(0, base.count("batch"))
            save(desk, approximate)
            assertRefused(HusbandryRefusal.TankOccupied) { save(desk, approximate) }
            assertEquals(1, base.count("batch"))
        }

    @Test
    fun `un bac n'est pris que par son propre lot, et seulement tant qu'il est en cours`() =
        runTest {
            val drafts = listOf("Bac 1", "Bac 2").map { TankDraft(it, TankType.Tarp, TankShape.Known(4_000)) }
            val farm = base.setup.complete(FarmDraft("Ferme A", "CM", "Africa/Douala", "clarias-gariepinus", true, null, drafts)).id
            val tanks = base.tanks.tanks(farm).map { it.id }

            suspend fun occupied() = tanks.map { assertNotNull(open(farm)(it)).occupied }
            val batch = save(assertNotNull(open(farm)(tanks.first())), approximate)
            assertEquals(listOf(true, false), occupied())
            base.batches.close(farm, batch.id)
            assertEquals(listOf(false, false), occupied())
        }
}
