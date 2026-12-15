package tech.foyang.pisca.core.ui.money

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.CostGauge
import tech.foyang.pisca.core.designsystem.components.CostPart
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.cost_parts_collapse
import tech.foyang.pisca.core.ui.resources.cost_parts_expand
import tech.foyang.pisca.core.ui.resources.cost_per_kg
import tech.foyang.pisca.core.ui.resources.cost_spoken
import tech.foyang.pisca.core.ui.resources.cost_spoken_loss
import tech.foyang.pisca.core.ui.resources.loss
import tech.foyang.pisca.core.ui.resources.loss_per_kg
import tech.foyang.pisca.core.ui.resources.margin_per_kg

/**
 * Le coût de revient du kg face au prix de vente (composants.md §6), montants écrits et lus par `core:ui`.
 * [cost], [price] et les postes sont dans la même devise.
 */
@Composable
public fun CostOfKg(
    cost: Money,
    price: Money,
    modifier: Modifier = Modifier,
    shares: List<CostShare> = emptyList(),
) {
    val margin = price - cost
    val costText = formattedMoney(cost)
    val priceText = formattedMoney(price)
    val marginText = formattedMoney(margin)
    val loss = margin.isNegative
    CostGauge(
        cost = cost.minor,
        price = price.minor,
        costText = stringResource(Res.string.cost_per_kg, costText),
        marginText = if (loss) stringResource(Res.string.loss_per_kg, marginText) else stringResource(Res.string.margin_per_kg, marginText),
        lossText = stringResource(Res.string.loss),
        spokenText =
            if (loss) {
                stringResource(Res.string.cost_spoken_loss, spokenMoney(cost), spokenMoney(price), spokenMoney(-margin))
            } else {
                stringResource(Res.string.cost_spoken, spokenMoney(cost), spokenMoney(price), spokenMoney(margin))
            },
        modifier = modifier,
        parts = shares.map { CostPart(it.label, formattedMoney(it.amount), it.amount.minor) },
        expandedLabel = stringResource(Res.string.cost_parts_collapse),
        collapsedLabel = stringResource(Res.string.cost_parts_expand),
    )
}
