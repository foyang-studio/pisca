package tech.foyang.pisca.feature.bacs

import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import java.lang.reflect.Proxy

/** Des bacs sans lot, nommés « Bac 1 », « Bac 2 »… */
internal fun emptyTanks(count: Int): List<TankOverview> =
    (1..count).map {
        TankOverview(
            Tank(TankId.new(), FarmId.new(), "Bac $it", TankType.Tarp, TankShape.Known(4_000), 4_000, FeedingMode.Satiety),
            current = null,
        )
    }

internal fun TankOverview.sheet(): TankSheet = TankSheet(this, FeedingChoices(), emptyList(), emptyMap())

/** Un dépôt que le test ne doit pas toucher : tout appel échoue. */
internal inline fun <reified T> untouched(): T =
    Proxy.newProxyInstance(
        T::class.java.classLoader,
        arrayOf(T::class.java),
    ) { _, method, _ ->
        error("appel inattendu : ${method.name}")
    } as T
