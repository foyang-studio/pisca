package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.screen_back

/**
 * L'en-tête réduit à une ligne, pour un formulaire qui n'a pas la hauteur de le garder entier : la flèche reste sous la main
 * pendant que le reste de l'eau défile. Posé au-dessus d'une `WaterScene`, il en a la couleur : au repos, on ne voit qu'une eau.
 */
@Composable
public fun HeaderStrip(
    title: String?,
    onBack: (() -> Unit)?,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val water = PiscaTheme.scenery.header
    val style = if (PiscaTheme.enlarged) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge
    CompositionLocalProvider(LocalContentColor provides water.content) {
        Row(
            modifier
                .fillMaxWidth()
                .background(water.top)
                .besideBar()
                .heightIn(min = PiscaLayout.touchTargetMin)
                .padding(start = PiscaSpacing.space1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) IconButton(onBack) { Icon(PiscaIcons.Back, stringResource(Res.string.screen_back)) }
            if (title == null) {
                Spacer(Modifier.weight(1f))
            } else {
                Text(title, Modifier.weight(1f).semantics { heading() }, style = style)
            }
            HeaderActions(onSearch, onHelp)
        }
    }
}
