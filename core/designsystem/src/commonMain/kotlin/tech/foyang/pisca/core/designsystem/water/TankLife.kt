package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.color.PiscaTankColors
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Vivier
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin
import kotlin.math.PI
import kotlin.math.sin

/** Ce qui vit dans l'eau d'un bac, entre les bords de [water] : ses deux silures s'il a un lot, des bulles sinon (ADR-016). */
internal class TankLife(
    private val water: Rect,
    private val colors: PiscaTankColors,
    private val silure: SideSilure,
    density: Density,
) {
    private val length =
        minOf(
            water.width * TankTwin.FISH_WIDTH_SHARE,
            water.height * TankTwin.FISH_HEIGHT_SHARE / SideSilure.ASPECT,
            with(density) { TankTwin.maxFish.toPx() },
        )
    private val look = look(1f)
    private val bubble = with(density) { TankTwin.bubble.toPx() }

    /** @param presence celle des silures : 1 dans un bac qui a un lot, 0 dans une eau seule, entre les deux pendant le fondu. */
    fun DrawScope.live(
        turn: Float,
        presence: Float,
    ) {
        if (presence < 1f) bubbles(turn, 1f - presence)
        if (presence > 0f) fish(turn, presence)
    }

    private fun look(alpha: Float) = SideSilure.Look(length, colors.fish, colors.shine, alpha)

    private fun DrawScope.fish(
        turn: Float,
        presence: Float,
    ) {
        val shown = if (presence < 1f) look(presence) else look
        for (place in SideSilure.Place.entries) {
            with(silure) { swim(place, turn, water, shown) }
        }
    }

    /** Elles montent du fond et s'effacent avant la surface. L'image à 1 est celle à 0. */
    private fun DrawScope.bubbles(
        turn: Float,
        presence: Float,
    ) {
        for (i in 0 until Vivier.BUBBLES) {
            val rise = (turn * Vivier.BUBBLE_RISES + i.toFloat() / Vivier.BUBBLES) % 1f
            // Des colonnes prises dans le désordre, sinon les bulles dessinent une diagonale.
            val column = (i * 2 % Vivier.BUBBLES + 0.5f) / Vivier.BUBBLES
            val at = Offset(water.left + water.width * column, water.bottom - water.height * rise)
            val radius = bubble * (if (i % 2 == 0) 1f else 0.6f)
            drawCircle(colors.shine, radius, at, sin(PI.toFloat() * rise) * presence * TankTwin.BUBBLE_OPACITY)
        }
    }
}
