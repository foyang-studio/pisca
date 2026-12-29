package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.WaterHeader
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.screen_back
import tech.foyang.pisca.core.ui.resources.screen_help
import tech.foyang.pisca.core.ui.resources.screen_search
import tech.foyang.pisca.core.ui.resources.screen_settings

/**
 * L'en-tête d'eau de chaque écran (ADR-016) : une rangée d'icônes (le retour s'il y a où revenir, puis la loupe de la
 * recherche unique et le « ? » de l'aide contextuelle, CA-04.1, CA-05.1), et le titre dessous, sur
 * toute la largeur. Un titre long passe ainsi à la ligne entre deux mots. Quand le texte est très grossi, le
 * titre prend un cran de moins : « Aujourd'hui » à 200 % se couperait au milieu du mot. Un rappel nul cache
 * son bouton. Sans [title], la rangée d'icônes reste seule : l'écran dit alors son nom à TalkBack par `paneTitle`.
 *
 * @param clock le temps de l'eau, à partager avec les bacs dessinés de l'écran.
 * @param content ce que l'écran dit encore dans l'eau, sous son titre.
 */
@Composable
public fun ScreenHeader(
    title: String?,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    clock: WaterClock = rememberWaterClock(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    WaterHeader(modifier, clock) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = PiscaLayout.touchTargetMin)
                    .padding(horizontal = PiscaSpacing.space1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(PiscaIcons.Back, contentDescription = stringResource(Res.string.screen_back)) }
            }
            Spacer(Modifier.weight(1f))
            if (onSearch != null) {
                IconButton(onClick = onSearch) { Icon(PiscaIcons.Search, contentDescription = stringResource(Res.string.screen_search)) }
            }
            if (onSettings != null) {
                IconButton(
                    onClick = onSettings,
                ) { Icon(PiscaIcons.Settings, contentDescription = stringResource(Res.string.screen_settings)) }
            }
            if (onHelp != null) {
                IconButton(onClick = onHelp) { Icon(PiscaIcons.Help, contentDescription = stringResource(Res.string.screen_help)) }
            }
        }
        if (title != null) {
            Text(
                title,
                style = if (PiscaTheme.enlarged) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                modifier =
                    Modifier
                        .padding(horizontal = PiscaLayout.marginCompact)
                        .padding(bottom = PiscaSpacing.space2)
                        .semantics { heading() },
            )
        }
        content()
    }
}
