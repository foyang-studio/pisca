package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import tech.foyang.pisca.core.designsystem.color.PiscaSceneryColors
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader as Tokens

/** Un morceau de l'eau d'une palette, immobile, qui remplit sa place : sa vague reste hors du cadre. */
internal fun Modifier.stillWater(scenery: PiscaSceneryColors): Modifier =
    drawWithCache {
        val whole = Size(size.width, size.height + Tokens.wave.toPx())
        val drawing = WaterHeaderDrawing(scenery.header, scenery.tankOnWater.shine, SideSilure(), silures = true, whole, this)
        onDrawBehind { with(drawing) { draw(0f) } }
    }
