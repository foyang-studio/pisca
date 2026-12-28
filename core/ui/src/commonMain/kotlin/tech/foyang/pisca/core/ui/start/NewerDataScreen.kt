package tech.foyang.pisca.core.ui.start

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.newer_data_safe
import tech.foyang.pisca.core.ui.resources.newer_data_title
import tech.foyang.pisca.core.ui.resources.newer_data_what
import tech.foyang.pisca.core.ui.resources.newer_data_why
import tech.foyang.pisca.core.ui.screen.ScreenHeader

/**
 * Le refus d'une base plus récente que l'app : d'abord que rien n'est perdu, puis pourquoi, puis quoi faire. Aucun bouton :
 * le reste de l'app ouvrirait la base.
 */
@Composable
public fun NewerDataScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.newer_data_title))
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        ) {
            Text(stringResource(Res.string.newer_data_safe), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(Res.string.newer_data_why),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(Res.string.newer_data_what), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
