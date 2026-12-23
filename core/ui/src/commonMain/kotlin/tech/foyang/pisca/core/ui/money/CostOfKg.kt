package tech.foyang.pisca.core.ui.money

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.CostGauge
import tech.foyang.pisca.core.designsystem.components.CostPart
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.cost_no_price
import tech.foyang.pisca.core.ui.resources.cost_parts_collapse
import tech.foyang.pisca.core.ui.resources.cost_parts_expand
import tech.foyang.pisca.core.ui.resources.cost_per_kg
import tech.foyang.pisca.core.ui.resources.cost_spoken
import tech.foyang.pisca.core.ui.resources.cost_spoken_loss
import tech.foyang.pisca.core.ui.resources.cost_spoken_no_price
import tech.foyang.pisca.core.ui.resources.loss
import tech.foyang.pisca.core.ui.resources.loss_per_kg
import tech.foyang.pisca.core.ui.resources.margin_per_kg
import tech.foyang.pisca.core.ui.resources.margin_thin

/**
 * Le coût de revient du kg face au prix de vente (composants.md §6), montants écrits et lus par `core:ui`.
 * Ce composant ne calcule rien (R5) : la marge vient du moteur de coûts, avec le coût et le prix.
 *
 * Sans prix de vente utilisable (non renseigné, nul, ou d'une autre devise que le coût), la jauge montre le
 * coût seul et le dit ; elle ne fait jamais tomber l'écran.
 *
 * @param margin `price − cost`, calculée par le domaine ; nulle si le prix n'est pas connu.
 */
@Composable
public fun CostOfKg(
    cost: Money,
    price: Money?,
    margin: Money?,
    modifier: Modifier = Modifier,
    shares: List<CostShare> = emptyList(),
) {
    val known = price != null && margin != null && price.minor > 0 && price.currency == cost.currency && margin.currency == cost.currency
    val costText = formattedMoney(cost)
    val loss = known && margin.isNegative
    val marginText =
        when {
            !known -> stringResource(Res.string.cost_no_price)
            loss -> stringResource(Res.string.loss_per_kg, formattedMoney(margin))
            else -> stringResource(Res.string.margin_per_kg, formattedMoney(margin))
        }
    val spokenText =
        when {
            !known -> stringResource(Res.string.cost_spoken_no_price, spokenMoney(cost))
            loss -> stringResource(Res.string.cost_spoken_loss, spokenMoney(cost), spokenMoney(price), spokenMoney(-margin))
            else -> stringResource(Res.string.cost_spoken, spokenMoney(cost), spokenMoney(price), spokenMoney(margin))
        }
    CostGauge(
        cost = cost.minor,
        price = price?.minor?.takeIf { known },
        costText = stringResource(Res.string.cost_per_kg, costText),
        marginText = marginText,
        lossText = stringResource(Res.string.loss),
        spokenText = spokenText,
        modifier = modifier,
        attentionText = stringResource(Res.string.margin_thin),
        parts =
            shares.filter { it.amount.currency == cost.currency }.map {
                CostPart(
                    it.label,
                    formattedMoney(it.amount),
                    it.amount.minor,
                )
            },
        expandedLabel = stringResource(Res.string.cost_parts_collapse),
        collapsedLabel = stringResource(Res.string.cost_parts_expand),
    )
}
