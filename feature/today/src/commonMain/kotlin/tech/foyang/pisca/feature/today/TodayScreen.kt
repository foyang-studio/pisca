package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.resources.bonjour
import tech.foyang.pisca.core.designsystem.resources.poissons
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.today.resources.Res
import tech.foyang.pisca.feature.today.resources.today_title
import tech.foyang.pisca.core.designsystem.resources.Res as DesignRes

/**
 * Écran « bonjour » du spike (spike-m1.md, S2) : aucun code métier. Aujourd'hui arrive en M2 ; dès M1,
 * il porte l'en-tête commun, pour que la recherche et l'aide s'ouvrent depuis le premier écran.
 */
@Composable
public fun TodayScreen(
    platform: String,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            ScreenHeader(stringResource(Res.string.today_title), onSearch = onSearch, onHelp = onHelp)
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(DesignRes.string.bonjour), style = MaterialTheme.typography.headlineMedium)
                Text(pluralStringResource(DesignRes.plurals.poissons, SPIKE_FISH, SPIKE_FISH), style = MaterialTheme.typography.bodyLarge)
                Text(platform, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private const val SPIKE_FISH = 238
