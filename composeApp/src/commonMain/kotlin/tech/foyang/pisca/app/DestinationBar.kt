package tech.foyang.pisca.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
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
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.screen.LocalSideInset

/**
 * [content] et, flottant dessus, la barre des destinations (ADR-017).
 *
 * En bas, elle se montre sur le premier écran de chaque destination ; les écrans plus profonds ont leur flèche de retour. Elle
 * s'efface devant le clavier. [content] reçoit la place qu'elle lui cache : un premier écran l'ajoute au bout de son défilement.
 *
 * À gauche, sur un grand écran, elle est toujours là une fois l'accueil fini. Sa place est dans [LocalSideInset].
 *
 * Sur un appareil à moitié ouvert, [content] prend un seul côté de la pliure et l'eau couvre l'autre, sauf s'il se sert des
 * deux ([spread]).
 *
 * Pas de `Scaffold` : il découpe son contenu, et l'eau de l'en-tête doit monter derrière l'heure.
 */
@Composable
internal fun WithDestinationBar(
    stack: RouteStack,
    typing: Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0,
    window: WindowShape = rememberWindowShape(),
    spread: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val side = window.barAtSide
    val fold = window.fold
    val water = PiscaTheme.scenery.header
    val page = MaterialTheme.colorScheme.background
    val behind = if (fold == null || spread) Modifier else Modifier.background(Brush.verticalGradient(listOf(water.top, water.bottom)))
    SubcomposeLayout(behind) { constraints ->
        val whole = IntRect(0, 0, constraints.maxWidth, constraints.maxHeight)
        val (clear, around) = window.places(whole, spread)
        val visible = if (side) stack.started else stack.atRoot && !typing
        val bar =
            subcompose(Slot.Bar) { key(side) { SlidingBar(stack, side, visible) } }
                .map { it.measure(Constraints(maxWidth = around.width, maxHeight = around.height)) }
        val inset = if (side) ((bar.maxOfOrNull { it.width } ?: 0) - clear.left).coerceAtLeast(0) else 0
        val under = if (side) 0 else bar.maxOfOrNull { it.height } ?: 0
        val screen =
            subcompose(Slot.Screen) {
                CompositionLocalProvider(LocalSideInset provides inset.toDp()) {
                    Box(Modifier.background(page)) { content(PaddingValues(bottom = under.toDp())) }
                }
            }.map { it.measure(Constraints.fixed(clear.width, clear.height)) }
        layout(whole.width, whole.height) {
            screen.forEach { it.place(clear.left, clear.top) }
            bar.forEach { it.place(around.left, around.bottom - it.height) }
        }
    }
}

/** La place de l'écran, puis celle de la barre, dans [whole]. À gauche, la barre ne croise qu'une pliure horizontale. */
private fun WindowShape.places(
    whole: IntRect,
    spread: Boolean,
): Pair<IntRect, IntRect> {
    val free = fold?.clearSide(whole.size) ?: whole
    val across = fold?.vertical == true && (barAtSide || spread)
    return (if (spread) whole else free) to (if (across) whole else free)
}

private enum class Slot { Screen, Bar }

@Composable
private fun SlidingBar(
    stack: RouteStack,
    side: Boolean,
    visible: Boolean,
) {
    val motion = PiscaTheme.motion
    val slideIn = if (side) slideInHorizontally(motion.defaultSpatial()) { -it } else slideInVertically(motion.defaultSpatial()) { it }
    val slideOut = if (side) slideOutHorizontally(motion.defaultSpatial()) { -it } else slideOutVertically(motion.defaultSpatial()) { it }
    val fadeIn = fadeIn(motion.defaultEffects())
    val fadeOut = fadeOut(motion.defaultEffects())
    AnimatedVisibility(
        visible = visible,
        enter = if (motion.reduced) fadeIn else slideIn + fadeIn,
        exit = if (motion.reduced) fadeOut else slideOut + fadeOut,
    ) {
        Box(if (side) Modifier.atSide() else Modifier.atBottom(), contentAlignment = Alignment.Center) {
            FloatingBar(
                items = Destination.entries.map { it.item() },
                selected = stack.current.ordinal,
                onSelect = { stack.select(Destination.entries[it]) },
                modifier = Modifier.semantics { isTraversalGroup = true },
                vertical = side,
            )
        }
    }
}

private fun Modifier.atBottom(): Modifier = fillMaxWidth().padding(PiscaComponentTokens.FloatingBar.margin)

/** Centrée dans la hauteur ; dans une fenêtre trop basse pour elle, ou au-dessus du clavier, elle défile. */
@Composable
private fun Modifier.atSide(): Modifier =
    fillMaxHeight()
        .verticalScroll(rememberScrollState())
        .padding(start = PiscaComponentTokens.FloatingBar.margin)
        .padding(vertical = PiscaSpacing.space2)

@Composable
private fun Destination.item(): FloatingBarItem =
    when (this) {
        Destination.Today -> FloatingBarItem(PiscaIcons.Water, stringResource(Res.string.destination_today))
        Destination.Tanks -> FloatingBarItem(PiscaIcons.Tank, stringResource(Res.string.destination_tanks))
        Destination.Farm -> FloatingBarItem(PiscaIcons.Farm, stringResource(Res.string.destination_farm))
    }
