package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.ui.format.waterVolume
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_next
import tech.foyang.pisca.feature.today.resources.today_tanks
import tech.foyang.pisca.feature.today.resources.today_title

/**
 * Aujourd'hui, tel que M1 peut le tenir : la ferme et les bacs enregistrés à l'accueil, et une phrase qui
 * dit ce qui n'est pas encore là. La journée (repas, tâches, conseiller) arrive en M2.
 */
@Composable
public fun TodayScreen(
    viewModel: TodayViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TodayContent(state, modifier, onSearch, onHelp, onSettings)
}

@Composable
public fun TodayContent(
    state: TodayUiState,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.today_title), onSearch = onSearch, onHelp = onHelp, onSettings = onSettings)
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        ) {
            state.farmName?.let { Text(it, style = MaterialTheme.typography.titleLarge) }
            if (state.loaded) Tanks(state.tanks)
            Text(
                stringResource(Res.string.today_next),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Tanks(tanks: List<Tank>) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(
            stringResource(Res.string.today_tanks),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        tanks.forEach { tank ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(PiscaSpacing.space4).semantics(mergeDescendants = true) {},
                    verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
                ) {
                    Text(tank.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        waterVolume(tank.volumeLiters),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
