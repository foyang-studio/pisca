package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.screen.besideBar

/** Une page qui n'a rien à montrer : ce qui se passe, ce qu'on peut faire, et le bouton pour le faire, s'il y en a un. */
@Composable
internal fun Notice(
    title: String,
    detail: String?,
    action: String?,
    onAction: () -> Unit,
) {
    Column(
        Modifier
            .besideBar()
            .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space6)
            .widthIn(max = PiscaLayout.proseMaxWidth),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
    ) {
        Column(
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (action != null) {
            Button(onAction, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical)) { Text(action) }
        }
    }
}
