package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.TaskRow
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.money.MoneyText
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_preview
import tech.foyang.pisca.feature.settings.resources.appearance_preview_detail
import tech.foyang.pisca.feature.settings.resources.appearance_preview_sentence
import tech.foyang.pisca.feature.settings.resources.appearance_preview_task
import tech.foyang.pisca.feature.settings.resources.appearance_preview_task_spoken
import tech.foyang.pisca.feature.settings.resources.appearance_preview_time

/**
 * L'aperçu en direct (composants.md §12) : une tâche, une phrase et un montant, peints avec le thème
 * courant. Il montre l'effet de chaque réglage sans quitter l'écran ; TalkBack annonce le changement.
 */
@Composable
internal fun AppearancePreviewCard(modifier: Modifier = Modifier) {
    // OutlinedCard trace son bord en outlineVariant, comme la maquette le demande.
    OutlinedCard(modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Text(
                stringResource(Res.string.appearance_preview),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TaskRow(
                time = stringResource(Res.string.appearance_preview_time),
                title = stringResource(Res.string.appearance_preview_task),
                detail = stringResource(Res.string.appearance_preview_detail),
                state = TaskState.Now,
                spokenText = stringResource(Res.string.appearance_preview_task_spoken),
            )
            Text(stringResource(Res.string.appearance_preview_sentence), style = MaterialTheme.typography.bodyMedium)
            MoneyText(Money(PREVIEW_AMOUNT, CurrencyCode.XAF))
        }
    }
}

/** Un montant d'exemple, dans la devise du Cameroun : il montre le style `moneyMedium`. */
private const val PREVIEW_AMOUNT: Long = 12_400
