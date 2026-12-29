package tech.foyang.pisca.core.designsystem.water

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader

/** L'eau libre d'un en-tête, relevée à chaque mise en page : ses silures ne nagent que là, jamais derrière un texte. */
internal class FreeWater {
    var zones: List<Rect> by mutableStateOf(emptyList())
}

/**
 * L'eau libre : [gap], entre les icônes, puis la plus grande place à droite de lignes voisines.
 *
 * @param rows les lignes du contenu, de haut en bas, chacune à la largeur de son texte.
 * @param edge là où l'eau s'arrête : son bord droit et sa vague.
 */
internal fun Density.freeWater(
    gap: Rect?,
    rows: List<Rect>,
    edge: Rect,
): List<Rect> {
    val beside =
        rows.indices.flatMap { first ->
            (first..rows.lastIndex).map { last ->
                val lines = rows.subList(first, last + 1)
                Rect(lines.maxOf { it.right }, lines.first().top, edge.right, minOf(lines.last().bottom, edge.bottom))
            }
        }
    // À silure égal, la place la plus haute : il y nage au milieu.
    val widest = beside.maxWithOrNull(compareBy<Rect>({ fishLength(it) }, { it.height }))
    return listOfNotNull(gap, widest).filter { fishLength(it) > 0f }
}

/** La longueur du silure qui tient dans [zone] et y garde de quoi avancer ; 0 si la place manque. */
internal fun Density.fishLength(zone: Rect): Float {
    val length =
        minOf(
            WaterHeader.fish.toPx(),
            zone.width * WaterHeader.FISH_SHARE,
            zone.height * WaterHeader.FISH_TALL / SideSilure.ASPECT,
        )
    return if (length < WaterHeader.fishMin.toPx()) 0f else length
}
