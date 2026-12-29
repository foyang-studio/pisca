package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader as Tokens

/**
 * L'en-tête d'eau des écrans principaux (composants.md §15, ADR-016) : une eau profonde, des rais de lumière, deux silures et une
 * vague en bas. Il grandit avec son contenu, dont le texte prend la couleur `header.content`.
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
    val colors = PiscaTheme.scenery.header
    val light = PiscaTheme.scenery.tankOnWater.shine
    val silure = remember { SideSilure() }
    val silures = !PiscaTheme.enlarged
    // L'app pose l'en-tête sous l'heure et la batterie ; son eau, elle, monte jusqu'au bord de l'écran.
    val above = WindowInsets.safeDrawing.getTop(LocalDensity.current).toFloat()
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .drawWithCache {
                    val drawing = WaterHeaderDrawing(colors, light, silure, silures, Size(size.width, size.height + above), this)
                    onDrawBehind { translate(top = -above) { with(drawing) { draw(clock.turn) } } }
                }.padding(bottom = Tokens.wave),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) { content() }
    }
}
