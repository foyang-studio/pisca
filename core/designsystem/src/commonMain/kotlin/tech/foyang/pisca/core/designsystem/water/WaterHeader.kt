package tech.foyang.pisca.core.designsystem.water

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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader as Tokens

/**
 * L'en-tête d'eau des écrans principaux (composants.md §15, ADR-016) : une eau profonde, des rais de lumière, deux silures au plus
 * et une vague en bas. Il grandit avec son contenu, dont le texte prend la couleur `header.content`.
 *
 * Les silures ne traversent aucun texte : ils nagent entre les icônes, et à droite des lignes de [content]. Une ligne qui prend
 * toute la largeur ne leur laisse rien. Quand le texte est très grossi, ils disparaissent : le dessin cède sa place au texte.
 * TalkBack ne lit que le contenu.
 *
 * @param clock le temps de l'eau, partagé par les dessins d'un même écran.
 * @param leading en haut à gauche, le retour.
 * @param trailing en haut à droite, les icônes de l'écran.
 * @param content les lignes de l'en-tête, l'une sous l'autre.
 */
@Composable
public fun WaterHeader(
    modifier: Modifier = Modifier,
    clock: WaterClock = rememberWaterClock(),
    leading: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
    inset: Dp = PiscaSpacing.space0,
    content: @Composable () -> Unit,
) {
    val colors = PiscaTheme.scenery.header
    CompositionLocalProvider(LocalContentColor provides colors.content) {
        val free = remember { FreeWater() }
        HeaderLayout(
            free,
            modifier.fillMaxWidth().livingWater(clock, free).padding(bottom = Tokens.wave),
            leading,
            trailing,
            content,
            inset,
        )
    }
}

@Composable
private fun Modifier.livingWater(
    clock: WaterClock,
    free: FreeWater,
): Modifier {
    val colors = PiscaTheme.scenery.header
    val silure = remember { SideSilure() }
    val silures = !PiscaTheme.enlarged
    // L'app pose l'en-tête sous l'heure et la batterie ; son eau, elle, monte jusqu'au bord de l'écran.
    val above = WindowInsets.safeDrawing.getTop(LocalDensity.current).toFloat()
    return drawWithCache {
        val zones = if (silures) free.zones.map { it.translate(0f, above) } else emptyList()
        val drawing = WaterHeaderDrawing(colors, silure, zones, Size(size.width, size.height + above), this)
        onDrawBehind { translate(top = -above) { with(drawing) { draw(clock.turn) } } }
    }
}

/** Les icônes sur une ligne, puis le contenu, ligne par ligne, à partir de [inset]. Ce qui reste d'eau libre est relevé dans [free]. */
@Composable
internal fun HeaderLayout(
    free: FreeWater,
    modifier: Modifier,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    content: @Composable () -> Unit,
    inset: Dp = PiscaSpacing.space0,
) {
    Layout(listOf(leading, trailing, content), modifier) { (starts, ends, lines), constraints ->
        val side = inset.roundToPx()
        val loose = Constraints(maxWidth = (constraints.maxWidth - side).coerceAtLeast(0), maxHeight = constraints.maxHeight)
        val start = starts.map { it.measure(loose) }
        val end = ends.map { it.measure(loose) }
        val rows = lines.map { it.measure(loose) }
        val bar = (start + end).maxOfOrNull { it.height } ?: 0
        val width = constraints.maxWidth
        val height = bar + rows.sumOf { it.height }

        val gap = Rect((side + start.width()).toFloat(), 0f, (width - end.width()).toFloat(), bar.toFloat())
        val tops = rows.runningFold(bar) { y, row -> y + row.height }
        val texts = rows.zip(tops) { row, top -> Rect(0f, top.toFloat(), (side + row.width).toFloat(), (top + row.height).toFloat()) }
        // La vague entame le bas de l'eau : les silures restent au-dessus.
        val edge = Rect(0f, 0f, width - PiscaSpacing.space2.toPx(), height - Tokens.wave.toPx())
        val zones = freeWater(gap.takeIf { bar > 0 }, texts, edge)
        // Écrit sans être relu ici : la mise en page ne doit pas dépendre de ce qu'elle produit.
        free.zones =
            if (layoutDirection == LayoutDirection.Rtl) {
                zones.map { Rect(width - it.right, it.top, width - it.left, it.bottom) }
            } else {
                zones
            }

        layout(width, height) {
            start.forEach { it.placeRelative(side, (bar - it.height) / 2) }
            end.forEach { it.placeRelative(width - end.width(), (bar - it.height) / 2) }
            rows.forEachIndexed { i, row -> row.placeRelative(side, tops[i]) }
        }
    }
}

private fun List<Placeable>.width(): Int = maxOfOrNull { it.width } ?: 0
