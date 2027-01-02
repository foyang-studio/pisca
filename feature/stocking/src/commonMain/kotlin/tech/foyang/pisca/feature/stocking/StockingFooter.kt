package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.stocking.StockingPreview
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.core.ui.weight.formattedWeight
import tech.foyang.pisca.feature.stocking.resources.Res
import tech.foyang.pisca.feature.stocking.resources.stocking_bar_about
import tech.foyang.pisca.feature.stocking.resources.stocking_bar_count
import tech.foyang.pisca.feature.stocking.resources.stocking_bar_dense
import tech.foyang.pisca.feature.stocking.resources.stocking_bar_weight
import tech.foyang.pisca.feature.stocking.resources.stocking_problems
import tech.foyang.pisca.feature.stocking.resources.stocking_retry
import tech.foyang.pisca.feature.stocking.resources.stocking_save_failed
import tech.foyang.pisca.feature.stocking.resources.stocking_save_new
import tech.foyang.pisca.feature.stocking.resources.stocking_save_under_way
import tech.foyang.pisca.feature.stocking.resources.stocking_saving

/** Le bouton qui enregistre, toujours sous la main, et au-dessus ce que l'app comprend pendant qu'on écrit. */
@Composable
internal fun StockingFooter(
    state: StockingUiState,
    onSubmit: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .besideBar()
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space3)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
        ) {
            val trouble =
                when {
                    state.saveFailed -> stringResource(Res.string.stocking_save_failed)
                    state.problems.isNotEmpty() -> stringResource(Res.string.stocking_problems)
                    else -> null
                }
            // Seule une erreur interrompt TalkBack : ce que l'app comprend change à chaque lettre.
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) { trouble?.let { ErrorText(it) } }
            if (trouble == null && !PiscaTheme.enlarged) {
                inShort(state.preview)?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
            }
            BigButton(stringResource(state.action()), onSubmit, enabled = !state.saving)
        }
    }
}

private fun StockingUiState.action() =
    when {
        saving -> Res.string.stocking_saving
        saveFailed -> Res.string.stocking_retry
        entry.underWay -> Res.string.stocking_save_under_way
        else -> Res.string.stocking_save_new
    }

/** « environ 235 dans le bac, 194 kg en tout », ou le bac trop plein ; `null` tant que l'effectif n'est pas connu. */
@Composable
internal fun inShort(preview: StockingPreview): String? {
    val fish = (preview.stock as? StockReading.Known)?.estimate?.fish
    val total = preview.biomassG
    return when {
        preview.load?.tooDense == true -> stringResource(Res.string.stocking_bar_dense)
        fish == null -> null
        total == null -> inTank(fish)
        else -> stringResource(Res.string.stocking_bar_weight, inTank(fish), formattedWeight(readable(total.value)))
    }
}

@Composable
private fun inTank(fish: Estimate): String =
    stringResource(if (fish.isExact) Res.string.stocking_bar_count else Res.string.stocking_bar_about, PiscaNumbers.group(fish.value))
