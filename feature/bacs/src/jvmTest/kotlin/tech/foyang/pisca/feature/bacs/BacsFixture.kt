package tech.foyang.pisca.feature.bacs

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.testing.FixedClock
import java.lang.reflect.Proxy

/** Des bacs sans lot, nommés « Bac 1 », « Bac 2 »… */
internal fun emptyTanks(count: Int): List<TankOverview> =
    (1..count).map {
        TankOverview(
            Tank(TankId.new(), FarmId.new(), "Bac $it", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety),
            current = null,
        )
    }

/** Un lot mis dans ce bac il y a douze jours, dont on lit [stock]. */
internal fun current(
    tankId: TankId,
    stock: StockReading?,
): CurrentBatch {
    val batch = Batch(BatchId.new(), FarmId.new(), BatchDraft(tankId, LocalDate(2026, 12, 17)))
    return CurrentBatch(batch, LocalDate(2026, 12, 29), 12, emptyMap(), stock)
}

internal fun TankOverview.sheet(): TankSheet = TankSheet(this, FeedingChoices(), emptyList(), emptyMap())

/** La lecture des bacs quand la ferme active est [activeFarm] : sans ferme, aucun bac, et aucun dépôt n'est touché. */
internal fun readTanks(activeFarm: suspend () -> FarmId?): ReadTanks =
    ReadTanks(
        object : ActiveFarm {
            override val state = MutableStateFlow(ActiveFarmState.Loading)

            override suspend fun current() = activeFarm()

            override suspend fun select(farmId: FarmId) = Unit
        },
        untouched(),
        untouched(),
        ReadCurrentBatches(untouched(), untouched(), untouched(), FixedClock()),
    )

/** Un dépôt que le test ne doit pas toucher : tout appel échoue. */
internal inline fun <reified T> untouched(): T =
    Proxy.newProxyInstance(
        T::class.java.classLoader,
        arrayOf(T::class.java),
    ) { _, method, _ ->
        error("appel inattendu : ${method.name}")
    } as T
