package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Un écran qui se sert des deux côtés d'une pliure (ADR-017) : [before] à gauche ou au-dessus, [after] à droite ou en dessous,
 * et rien dessous. Seul le côté où est la barre lui laisse sa place.
 */
@Composable
public fun AcrossFold(
    fold: WindowFold,
    modifier: Modifier = Modifier,
    before: @Composable () -> Unit,
    after: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val none = PiscaSpacing.space0
        val bar = LocalSideInset.current
        // Face à une pliure horizontale, la barre prend le plus grand côté ; sinon elle est à gauche.
        val barAfter = !fold.vertical && fold.clearSide(IntSize(constraints.maxWidth, constraints.maxHeight)).top > 0
        val first = if (barAfter) none else bar
        val second = if (barAfter) bar else none
        with(LocalDensity.current) {
            if (fold.vertical) {
                Row {
                    Side(first, Modifier.fillMaxHeight().width(fold.bounds.left.toDp()), before)
                    Spacer(Modifier.width(fold.bounds.width.toDp()))
                    Side(second, Modifier.fillMaxHeight().weight(1f), after)
                }
            } else {
                Column {
                    Side(first, Modifier.fillMaxWidth().height(fold.bounds.top.toDp()), before)
                    Spacer(Modifier.height(fold.bounds.height.toDp()))
                    Side(second, Modifier.fillMaxWidth().weight(1f), after)
                }
            }
        }
    }
}

@Composable
private fun Side(
    bar: Dp,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSideInset provides bar) { Box(modifier) { content() } }
}
