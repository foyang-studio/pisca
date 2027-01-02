package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_failed
import tech.foyang.pisca.feature.today.resources.today_future
import tech.foyang.pisca.feature.today.resources.today_recorded
import tech.foyang.pisca.feature.today.resources.today_recorded_undo

/** La réponse à un geste, posée en bas : « c'est noté », avec de quoi l'annuler pendant dix secondes (CA-21.3). */
@Composable
internal fun NoticeBar(
    day: FarmDay,
    notice: DayNotice,
    actions: DayActions,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier
            .besideBar()
            .padding(PiscaSpacing.space3)
            .widthIn(max = PiscaLayout.proseMaxWidth)
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        MaterialTheme.shapes.large,
        MaterialTheme.colorScheme.inverseSurface,
        MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Row(
            Modifier.padding(horizontal = PiscaSpacing.space4, vertical = PiscaSpacing.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (notice) {
                is DayNotice.Fed -> {
                    val quantity = day.line(notice.key)?.let { day.quantityText(it, notice.quantity) }.orEmpty()
                    Text(
                        stringResource(Res.string.today_recorded, notice.tankName, quantity),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    TextButton({ actions.undo(notice.key) }) {
                        Text(stringResource(Res.string.today_recorded_undo), color = MaterialTheme.colorScheme.inversePrimary)
                    }
                }

                DayNotice.Failed, DayNotice.InFuture -> {
                    Text(
                        stringResource(if (notice == DayNotice.InFuture) Res.string.today_future else Res.string.today_failed),
                        Modifier.weight(1f).padding(vertical = PiscaSpacing.space2),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}
