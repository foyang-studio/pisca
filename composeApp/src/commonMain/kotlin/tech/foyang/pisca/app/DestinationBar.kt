package tech.foyang.pisca.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.app.resources.Res
import tech.foyang.pisca.app.resources.destination_farm
import tech.foyang.pisca.app.resources.destination_tanks
import tech.foyang.pisca.app.resources.destination_today
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.FloatingBar
import tech.foyang.pisca.core.designsystem.components.FloatingBarItem
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens

/**
 * [content] et, flottant dessus, la barre des destinations (ADR-017). Elle se montre sur le premier écran de chaque destination ;
 * les écrans plus profonds ont leur flèche de retour. Elle s'efface devant le clavier.
 *
 * [content] reçoit la place que la barre lui cache : un premier écran l'ajoute au bout de son défilement.
 *
 * Pas de `Scaffold` : il découpe son contenu, et l'eau de l'en-tête doit monter derrière l'heure.
 */
@Composable
internal fun WithDestinationBar(
    stack: RouteStack,
    typing: Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0,
    content: @Composable (PaddingValues) -> Unit,
) {
    SubcomposeLayout { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val bar = subcompose(Slot.Bar) { SlidingBar(stack, visible = stack.atRoot && !typing) }.map { it.measure(loose) }
        val barHeight = bar.maxOfOrNull { it.height } ?: 0
        val screen = subcompose(Slot.Screen) { content(PaddingValues(bottom = barHeight.toDp())) }.map { it.measure(constraints) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            screen.forEach { it.place(0, 0) }
            bar.forEach { it.place(0, constraints.maxHeight - it.height) }
        }
    }
}

private enum class Slot { Screen, Bar }

@Composable
private fun SlidingBar(
    stack: RouteStack,
    visible: Boolean,
) {
    val motion = PiscaTheme.motion
    val slideIn = slideInVertically(motion.defaultSpatial()) { it }
    val slideOut = slideOutVertically(motion.defaultSpatial()) { it }
    val fadeIn = fadeIn(motion.defaultEffects())
    val fadeOut = fadeOut(motion.defaultEffects())
    AnimatedVisibility(
        visible = visible,
        enter = if (motion.reduced) fadeIn else slideIn + fadeIn,
        exit = if (motion.reduced) fadeOut else slideOut + fadeOut,
    ) {
        Box(Modifier.fillMaxWidth().padding(PiscaComponentTokens.FloatingBar.margin), contentAlignment = Alignment.Center) {
            FloatingBar(
                items = Destination.entries.map { it.item() },
                selected = stack.current.ordinal,
                onSelect = { stack.select(Destination.entries[it]) },
                modifier = Modifier.semantics { isTraversalGroup = true },
            )
        }
    }
}

@Composable
private fun Destination.item(): FloatingBarItem =
    when (this) {
        Destination.Today -> FloatingBarItem(PiscaIcons.Water, stringResource(Res.string.destination_today))
        Destination.Tanks -> FloatingBarItem(PiscaIcons.Tank, stringResource(Res.string.destination_tanks))
        Destination.Farm -> FloatingBarItem(PiscaIcons.Farm, stringResource(Res.string.destination_farm))
    }
