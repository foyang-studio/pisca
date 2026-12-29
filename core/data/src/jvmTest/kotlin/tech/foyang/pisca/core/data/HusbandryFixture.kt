package tech.foyang.pisca.core.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.husbandry.ReadBatchStock
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Une ferme et son bac sur une base réelle ; l'horloge part du 11 janvier 2027, 6 h à Douala. */
class HusbandryFixture(
    val base: TestBase,
    val farm: Farm,
    val tank: Tank,
) {
    val readStock = ReadBatchStock(base.journal, StockEstimator(RealSpeciesPack.parameters.mortality))

    suspend fun start(count: Long? = 300): Batch = base.batches.start(farm.id, draft(count))

    fun draft(count: Long? = 300) = BatchDraft(tank.id, STOCKED_ON, count)

    suspend fun Batch.record(entry: HusbandryEntry): HusbandryEvent = base.journal.record(farmId, id, entry)

    suspend fun Batch.events(): List<HusbandryEvent> = base.journal.events(farmId, id)

    suspend fun Batch.totals() = checkNotNull(base.batches.totals(farmId, id))

    suspend fun Batch.stock(today: LocalDate = TODAY) = readStock(this, today)

    suspend fun Batch.fish(today: LocalDate = TODAY): Long = (stock(today) as StockReading.Known).estimate.fish.value

    companion object {
        val TODAY = LocalDate(2027, 1, 11)
        val STOCKED_ON = LocalDate(2027, 1, 1)

        suspend fun create(base: TestBase = TestBase()): HusbandryFixture {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            return HusbandryFixture(base, farm, base.tanks.add(farm.id, TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000))))
        }

        fun meal(
            quantity: FeedQuantity,
            rank: Int = 1,
            date: LocalDate = TODAY,
        ) = HusbandryEntry.Meal(FedMeal(date, LocalTime(6 + rank, 0), MealSlot(rank, 4), quantity, FeedingMode.Satiety))

        suspend fun assertRefused(
            refusal: HusbandryRefusal,
            block: suspend () -> Unit,
        ) {
            assertEquals(refusal, assertFailsWith<HusbandryRefusedException> { block() }.refusal)
        }
    }
}
