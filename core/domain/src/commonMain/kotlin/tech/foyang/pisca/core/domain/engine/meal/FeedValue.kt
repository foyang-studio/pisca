package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.domain.engine.twin.StandingStock
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money

/** La valeur de [grams] d'aliment, exacte en entiers jusqu'au seul arrondi (R1) : le calcul de la valeur sur pied. */
internal fun feedValue(
    grams: Long,
    pricePerKg: Money,
): Money = StandingStock.value(Estimate.exact(grams), pricePerKg).central
