package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader as Tokens

/**
 * L'en-tête d'eau des écrans principaux (composants.md §15, ADR-016) : une eau profonde, des rais de lumière, deux silures et une
 * vague en bas. Il grandit avec son contenu, dont le texte prend la couleur `water.onHeader`.
 *
 * Quand le texte est très grossi, les silures disparaissent : le dessin cède sa place au texte. TalkBack ne lit que le contenu.
 *
 * @param clock le temps de l'eau, partagé par les dessins d'un même écran.
 */
@Composable
public fun WaterHeader(
    modifier: Modifier = Modifier,
    clock: WaterClock = rememberWaterClock(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PiscaTheme.domain.water
    val light = PiscaTheme.domain.tankOnWater.shine
    val silure = remember { SideSilure() }
    val silures = !PiscaTheme.enlarged
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .drawWithCache {
                    val drawing = WaterHeaderDrawing(colors, light, silure, silures, size, this)
                    onDrawBehind { with(drawing) { draw(clock.turn) } }
                }.padding(bottom = Tokens.wave),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onHeader) { content() }
    }
}
