package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize

/**
 * La pliure d'un appareil à moitié ouvert, ou sa charnière : aucun texte ni bouton ne passe dessous (ADR-017).
 *
 * @property bounds en pixels, à partir du coin de l'app.
 * @property vertical vrai si elle sépare la gauche de la droite, faux si elle sépare le haut du bas.
 */
@Immutable
public data class WindowFold(
    val bounds: IntRect,
    val vertical: Boolean,
) {
    /** Le plus grand côté d'une place de [size]. À égalité : à droite, loin de la barre ; en haut, loin de la main. */
    public fun clearSide(size: IntSize): IntRect {
        val whole = IntRect(IntOffset.Zero, size)
        return if (vertical) {
            val before = whole.copy(right = bounds.left.coerceIn(0, size.width))
            val after = whole.copy(left = bounds.right.coerceIn(0, size.width))
            if (before.width > after.width) before else after
        } else {
            val above = whole.copy(bottom = bounds.top.coerceIn(0, size.height))
            val below = whole.copy(top = bounds.bottom.coerceIn(0, size.height))
            if (below.height > above.height) below else above
        }
    }
}

/** La pliure de la fenêtre, pour ce qui s'ouvre au milieu d'elle : une question, un dialogue. `null` s'il n'y en a pas. */
public val LocalWindowFold: ProvidableCompositionLocal<WindowFold?> = compositionLocalOf { null }

/** Centre un dialogue d'un côté de la pliure, plutôt qu'au milieu, dessous. Sans pliure, ne change rien. */
@Composable
public fun Modifier.clearOfFold(): Modifier {
    val fold = LocalWindowFold.current ?: return this
    return fillMaxSize().layout { measurable, constraints ->
        val size = IntSize(constraints.maxWidth, constraints.maxHeight)
        val side = fold.clearSide(size)
        val placeable = measurable.measure(Constraints(maxWidth = side.width, maxHeight = side.height))
        layout(size.width, size.height) {
            placeable.place(side.left + (side.width - placeable.width) / 2, side.top + (side.height - placeable.height) / 2)
        }
    }
}
