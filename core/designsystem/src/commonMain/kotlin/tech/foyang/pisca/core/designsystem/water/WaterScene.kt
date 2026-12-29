package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens

/**
 * Une vue sous l'eau dans une page (composants.md §18) : la même eau que l'en-tête, ses rais et sa vague, autour de [content],
 * dont le texte prend la couleur `header.content`. Aucun silure n'y nage : ceux du bac dessiné suffisent.
 */
@Composable
public fun WaterScene(
    clock: WaterClock,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PiscaTheme.scenery.header
    val silure = remember { SideSilure() }
    CompositionLocalProvider(LocalContentColor provides colors.content) {
        Column(
            modifier
                .drawWithCache {
                    val drawing = WaterHeaderDrawing(colors, silure, emptyList(), size, this)
                    onDrawBehind { with(drawing) { draw(clock.turn) } }
                }.padding(bottom = PiscaComponentTokens.WaterHeader.wave),
            content = content,
        )
    }
}
