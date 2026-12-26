package tech.foyang.pisca.core.domain.engine.twin

import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money

/** Un montant estimé : sa devise et la fourchette de ses unités mineures. */
public data class MoneyEstimate(
    val currency: CurrencyCode,
    val minor: Estimate,
) {
    public val central: Money get() = Money(minor.value, currency)
    public val low: Money get() = Money(minor.low, currency)
    public val high: Money get() = Money(minor.high, currency)
}
