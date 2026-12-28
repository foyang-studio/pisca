package tech.foyang.pisca.core.testing

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp

/**
 * Ce qui, à l'écran, se touche mal (ENF-5, Q10) : une cible de moins de [minimum], ou deux cibles qui se recouvrent.
 *
 * Compose agrandit de lui-même la zone touchable d'un petit élément. La taille seule ne prouverait donc rien : une
 * ligne trop basse aurait bien sa zone, prise sur celle de ses voisines. C'est le recouvrement qui la trahit.
 * Une cible coupée par le bas de l'écran n'est pas jugée : elle se touche en entier après défilement.
 */
public fun SemanticsNodeInteractionsProvider.touchTargetProblems(minimum: Dp): List<String> {
    val screen = onRoot().fetchSemanticsNode().boundsInRoot
    val targets =
        onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            .filter { it.positionInRoot.y + it.size.height <= screen.bottom }
    check(targets.isNotEmpty()) { "Aucune cible trouvée : le contrôle ne lit rien" }
    val floor = with(targets.first().layoutInfo.density) { minimum.toPx() } - ROUNDING_PX
    val small =
        targets
            .filter { it.touchBoundsInRoot.height < floor || it.touchBoundsInRoot.width < floor }
            .map { "trop petite : ${it.label()} ${it.touchBoundsInRoot.size}" }
    val overlapping =
        targets.flatMapIndexed { index, one ->
            targets
                .drop(index + 1)
                .filter { !one.contains(it) && !it.contains(one) && one.touchBoundsInRoot.covers(it.touchBoundsInRoot) }
                .map { "se recouvrent : ${one.label()} et ${it.label()}" }
        }
    return small + overlapping
}

private fun SemanticsNode.contains(other: SemanticsNode): Boolean = generateSequence(other.parent) { it.parent }.any { it.id == id }

private fun Rect.covers(other: Rect): Boolean = intersect(other).let { it.width > ROUNDING_PX && it.height > ROUNDING_PX }

private fun SemanticsNode.label(): String =
    config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
        ?: config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
        ?: "sans nom"

/** Un pixel d'arrondi, de part et d'autre. */
private const val ROUNDING_PX = 1f
