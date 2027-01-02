package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.RangeConfidence
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.StockSignal
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimate
import tech.foyang.pisca.core.domain.stocking.HarvestLoad
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.domain.stocking.StockingPreview
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.ui.form.ErrorText
import tech.foyang.pisca.core.ui.form.QuietText
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.format.WeightFormatter
import tech.foyang.pisca.core.ui.money.EstimateText
import tech.foyang.pisca.core.ui.money.MoneyText
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_summary
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_biomass
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count_contradicts
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count_range
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count_sold_weight
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count_start
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_count_unknown
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_impossible
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_load
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_load_dense
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_load_fits
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_spent
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_spent_basis
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_weight_curve
import tech.foyang.pisca.feature.stocking.resources.stocking_summary_weight_given
import kotlin.math.ceil
import kotlin.math.roundToLong

/** Ce que l'app comprend de la saisie, sous les yeux de l'éleveur avant qu'il enregistre. Rien à dire, rien à l'écran. */
@Composable
internal fun StockingSummary(
    entry: StockingEntry,
    preview: StockingPreview,
) {
    if (listOf(preview.stock, preview.spent, preview.impossible).all { it == null }) return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
            Text(
                stringResource(Res.string.stocking_summary),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            preview.impossible?.let { ErrorText(impossibleText(it)) }
            when (val stock = preview.stock) {
                is StockReading.Known -> KnownCount(stock.estimate)
                is StockReading.Unknown -> UnknownCount(entry)
                null -> Unit
            }
            val biomass = preview.biomassG
            val weight = preview.weight
            if (biomass != null && weight != null) Biomass(biomass, weight)
            preview.load?.let { Load(it) }
            preview.spent?.let { spent ->
                Fact(stringResource(Res.string.stocking_summary_spent)) {
                    MoneyText(spent)
                    QuietText(stringResource(Res.string.stocking_summary_spent_basis))
                }
            }
        }
    }
}

@Composable
private fun Fact(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun KnownCount(estimate: StockEstimate) {
    val declared = estimate.basis == EstimateBasis.Declared
    Fact(stringResource(Res.string.stocking_summary_count)) {
        EstimateText(
            estimate.fish,
            basis = stringResource(if (declared) Res.string.stocking_summary_count_range else Res.string.stocking_summary_count_start),
            confidence = if (declared) RangeConfidence.Wide else RangeConfidence.Tight,
        )
        if (StockSignal.DeclarationContradicts in estimate.signals) {
            QuietText(stringResource(Res.string.stocking_summary_count_contradicts))
        }
    }
}

@Composable
private fun UnknownCount(entry: StockingEntry) {
    // Le départ est connu, mais une vente en kilos empêche de déduire : la cause se dit, avec ce qui la lève.
    val soldByWeight = entry.underWay && entry.headcount == Headcount.FromStart
    val text = if (soldByWeight) Res.string.stocking_summary_count_sold_weight else Res.string.stocking_summary_count_unknown
    Fact(stringResource(Res.string.stocking_summary_count)) { QuietText(stringResource(text)) }
}

@Composable
private fun Biomass(
    biomassG: Estimate,
    weight: WeightEstimate,
) {
    val notation = rememberWeightNotation()
    val guessed = weight.basis == EstimateBasis.Curve
    val basis = if (guessed) Res.string.stocking_summary_weight_curve else Res.string.stocking_summary_weight_given
    Fact(stringResource(Res.string.stocking_summary_biomass)) {
        EstimateText(
            biomassG,
            basis = stringResource(basis, formattedWeight(weight.grams.value)),
            write = { WeightFormatter.format(readable(it), notation) },
            confidence = if (guessed) RangeConfidence.Wide else RangeConfidence.Tight,
        )
    }
}

@Composable
private fun Load(load: HarvestLoad) {
    val expected = PiscaNumbers.group(load.kgPerM3.roundToLong())
    val most = PiscaNumbers.group(load.maxKgPerM3.roundToLong())
    Fact(stringResource(Res.string.stocking_summary_load)) {
        if (load.tooDense) {
            // Le volume s'arrondit vers le haut : arrondi vers le bas, il ne suffirait pas.
            val volume = PiscaNumbers.decimal(ceil(load.recommendedM3 * TENTHS - ROUNDING_NOISE).toLong(), decimals = 1)
            Text(
                stringResource(Res.string.stocking_summary_load_dense, moreThan(expected, most, load), most, volume),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            QuietText(stringResource(Res.string.stocking_summary_load_fits, expected, most))
        }
    }
}

/** « 40 pour 40 au plus » ne dirait pas pourquoi c'est trop : juste au-dessus du maximum, la charge s'écrit au dixième. */
private fun moreThan(
    expected: String,
    most: String,
    load: HarvestLoad,
): String = if (expected != most) expected else PiscaNumbers.decimal(ceil(load.kgPerM3 * TENTHS).toLong(), decimals = 1)

@Composable
private fun impossibleText(refusal: TakeoverRefusal): String =
    stringResource(
        Res.string.stocking_summary_impossible,
        PiscaNumbers.group(refusal.deaths),
        PiscaNumbers.group(refusal.sold),
        PiscaNumbers.group(refusal.deaths + refusal.sold),
        PiscaNumbers.group(refusal.stockedCount),
    )

/** Au-delà de dix kilos, une estimation s'écrit au kilo : « 194,31 kg » ferait croire à une balance. */
internal fun readable(grams: Long): Long =
    if (grams < WHOLE_KILOGRAMS_FROM) grams else (grams + GRAMS_PER_KILOGRAM / 2) / GRAMS_PER_KILOGRAM * GRAMS_PER_KILOGRAM

private const val GRAMS_PER_KILOGRAM = 1_000L
private const val WHOLE_KILOGRAMS_FROM = 10_000L

private const val TENTHS = 10

/** 5,4 × 10 vaut 54,00000000000001 en virgule flottante : sans cette marge, le plafond écrirait 5,5. */
private const val ROUNDING_NOISE = 1e-6
