package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import tech.foyang.pisca.core.designsystem.color.PiscaSceneryColors
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader as Tokens

/**
 * Un morceau de l'eau d'une palette, immobile, qui remplit sa place : sa vague reste hors du cadre.
 *
 * @param free là où aucun texte n'est écrit : le silure n'est que là.
 */
internal fun Modifier.stillWater(
    scenery: PiscaSceneryColors,
    free: CacheDrawScope.() -> Rect,
): Modifier =
    drawWithCache {
        val whole = Size(size.width, size.height + Tokens.wave.toPx())
        val zones = listOf(free()).filter { fishLength(it) > 0f }
        val drawing = WaterHeaderDrawing(scenery.header, scenery.tankOnWater.shine, SideSilure(), zones, whole, this)
        onDrawBehind { with(drawing) { draw(0f) } }
    }
