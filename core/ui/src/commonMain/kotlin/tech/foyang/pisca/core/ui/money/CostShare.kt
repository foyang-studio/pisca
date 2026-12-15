package tech.foyang.pisca.core.ui.money

import tech.foyang.pisca.core.model.Money

/** Un poste du coût de revient : « Aliment », 1 010 F le kg. */
public class CostShare(
    public val label: String,
    public val amount: Money,
)
