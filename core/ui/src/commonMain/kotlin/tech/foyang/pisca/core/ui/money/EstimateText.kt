package tech.foyang.pisca.core.ui.money

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.RangeConfidence
import tech.foyang.pisca.core.designsystem.components.RangeFigure
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.range_spoken
import tech.foyang.pisca.core.ui.resources.range_spoken_exact

/**
 * Une estimation avec sa fourchette (composants.md §2) : « 235 », « entre 230 et 241 ». [write] écrit une
 * valeur avec son unité (« 182 g ») ; [basis] dit d'où vient l'estimation (« d'après la pesée du 2 déc. »).
 */
@Composable
public fun EstimateText(
    estimate: Estimate,
    basis: String,
    modifier: Modifier = Modifier,
    write: (Long) -> String = PiscaNumbers::group,
    confidence: RangeConfidence = RangeConfidence.Tight,
    refineLabel: String? = null,
    onRefine: () -> Unit = {},
) {
    val value = write(estimate.value)
    val low = write(estimate.low)
    val high = write(estimate.high)
    RangeFigure(
        valueText = value,
        lowText = low,
        highText = high,
        basisText = basis,
        // Une fourchette de largeur nulle se lit comme un chiffre simple (composants.md §2).
        spokenText =
            if (estimate.low == estimate.high) {
                stringResource(Res.string.range_spoken_exact, value, basis)
            } else {
                stringResource(Res.string.range_spoken, value, low, high, basis)
            },
        low = estimate.low,
        estimate = estimate.value,
        high = estimate.high,
        modifier = modifier,
        confidence = confidence,
        refineLabel = refineLabel,
        onRefine = onRefine,
    )
}
