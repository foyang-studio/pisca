package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntSize
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Les caustiques du concept A : une texture basse résolution, étirée sur l'écran. [FrameWatch]
 * les éteint si l'appareil perd des images (identite.md §5.5). Pendant l'attente des données, leur texture ne se recalcule pas.
 *
 * @param unit l'unité du décor, en pixels.
 */
internal class Caustics(
    size: Size,
    unit: Float,
) {
    private val cells =
        IntSize(
            ceil(size.width / (unit * Goutte.CAUSTIC_CELL_UNITS)).toInt().coerceAtLeast(1),
            ceil(size.height / (unit * Goutte.CAUSTIC_CELL_UNITS)).toInt().coerceAtLeast(1),
        )
    private val image by lazy { ImageBitmap(cells.width, cells.height) }
    private val scope = CanvasDrawScope()
    private var ready = false

    fun DrawScope.draw(
        timeMillis: Long,
        strength: Float,
        frozen: Boolean,
    ) {
        if (strength <= Goutte.MIN_STRENGTH) return
        if (!(frozen && ready)) renderCaustics(timeMillis, strength)
        drawImage(
            image,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            filterQuality = FilterQuality.Low,
        )
    }

    /** La texture basse résolution des caustiques à l'instant [timeMillis]. */
    private fun DrawScope.renderCaustics(
        timeMillis: Long,
        strength: Float,
    ) {
        ready = true
        val seconds = timeMillis / MILLIS
        val foam = BrandColorTokens.foam
        scope.draw(
            this,
            layoutDirection,
            Canvas(image),
            Size(cells.width.toFloat(), cells.height.toFloat()),
        ) {
            for (j in 0 until cells.height) {
                for (i in 0 until cells.width) {
                    val x = i * Goutte.CAUSTIC_STEP
                    val y = j * Goutte.CAUSTIC_STEP
                    // La fonction de la référence jouable (splash.js) : quatre ondes, leurs nombres d'onde et leurs vitesses.
                    val v =
                        sin(x * 0.9f + seconds * 1.1f) + sin(y * 0.7f - seconds * 0.8f) + sin((x + y) * 0.5f + seconds * 1.3f) +
                            sin(hypot(x - 4f, y - 7f) * 0.8f - seconds * 1.7f)
                    val light = (1 - abs(sin(v * 1.1f))).pow(Goutte.CAUSTIC_SHARPNESS)
                    drawRect(foam.copy(alpha = light * strength), Offset(i.toFloat(), j.toFloat()), Size(1f, 1f), blendMode = BlendMode.Src)
                }
            }
        }
    }

    private companion object {
        const val MILLIS = 1000f
    }
}
