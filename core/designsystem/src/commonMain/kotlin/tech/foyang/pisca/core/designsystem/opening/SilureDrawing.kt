package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.TAU
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.lerp
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Silures as Motion

/**
 * Les silures de l'ouverture (ADR-016), vus du dessus comme la surface. Tout ce qui se dessine est gardé d'une image à
 * l'autre : l'échine, les tracés, les traits et le dégradé. Chaque image ne fait que les remplir et les placer.
 *
 * Chaque corps se dessine à la longueur 1, puis s'agrandit.
 */
internal class SilureDrawing(
    private val size: Size,
) {
    private val steps = Motion.SPINE_STEPS
    private val spineY = FloatArray(steps + 1)
    private val spineX = FloatArray(steps + 1) { -it.toFloat() / steps }
    private val halfWidth = FloatArray(steps + 1) { SilureShape.halfWidth(it.toFloat() / steps) }

    private val body = Path()
    private val fins = Path()
    private val dorsal = Path()
    private val barbels = Path()

    private val back =
        Brush.verticalGradient(
            0f to BrandColorTokens.fishEdge,
            MIDDLE to BrandColorTokens.fishBack,
            1f to BrandColorTokens.fishEdge,
            startY = -BACK_HALF_HEIGHT,
            endY = BACK_HALF_HEIGHT,
        )
    private val dorsalStroke = Stroke(Motion.DORSAL_WIDTH, cap = StrokeCap.Round)

    /** Un trait d'un pixel au moins, quelle que soit la taille du silure. */
    private val barbelStrokes = SilureStart.scene.map { Stroke(maxOf(Motion.BARBEL_WIDTH, 1f / it.lengthPx()), cap = StrokeCap.Round) }

    private fun SilureStart.lengthPx(): Float = length * size.width

    /**
     * Les cinq silures à [elapsedMillis] du début de leur nage.
     *
     * @param strength leur présence, de 0 à 1.
     * @param scatter l'écart depuis l'impact de la goutte en [from], de 0 (ils nagent) à 1 (ils ont fui).
     */
    fun DrawScope.draw(
        elapsedMillis: Float,
        strength: Float,
        scatter: Float,
        from: Offset,
    ) {
        if (strength <= MIN_STRENGTH) return
        val seconds = elapsedMillis / MILLIS
        val eased = 1f - (1f - scatter) * (1f - scatter) * (1f - scatter)
        for (index in SilureStart.scene.indices) {
            val fish = SilureStart.scene[index]
            val swimming = fish.heading + sin(seconds * Motion.DRIFT_RATE + fish.phase) * Motion.DRIFT
            var x = (fish.at.x + cos(fish.heading) * fish.speed * seconds) * size.width
            var y = fish.at.y * size.height + sin(fish.heading) * fish.speed * seconds * size.width
            // Il se détourne de la goutte, par le plus court, et s'en éloigne.
            val away = atan2(y - from.y, x - from.x)
            val turn = shortest(away - swimming)
            x += cos(away) * size.width * Motion.SCATTER_REACH * eased * scatter
            y += sin(away) * size.width * Motion.SCATTER_REACH * eased * scatter
            val wave = seconds * Motion.WAVE_RATE + fish.phase * Motion.WAVE_PHASE + eased * Motion.SCATTER_WAVE
            shape(wave, amplitude = 1f + Motion.SCATTER_BEAT * sin(PI.toFloat() * scatter))
            swim(
                at = Offset(x, y),
                heading = swimming + turn * min(1f, eased * Motion.SCATTER_TURN),
                length = fish.lengthPx(),
                alpha = strength * lerp(Motion.ALPHA_FAR, Motion.ALPHA_NEAR, fish.depth) * (1f - Motion.SCATTER_FADE * scatter),
                barbelStroke = barbelStrokes[index],
            )
        }
    }

    /** Remplit les tracés pour un corps de longueur 1 dont l'ondulation est à la phase [wave]. */
    private fun shape(
        wave: Float,
        amplitude: Float,
    ) {
        for (i in 0..steps) {
            val s = -spineX[i]
            spineY[i] = sin(wave - s * Motion.WAVE_LAG) * amplitude * (Motion.WAVE_BASE + Motion.WAVE_TAIL * s * s)
        }
        shapeBody()
        shapeDorsal()
        fins.rewind()
        barbels.rewind()
        for (side in SIDES) {
            shapeFin(side, sin(wave * Motion.FIN_RATE) * Motion.FIN_BEAT)
            shapeBarbels(side, wave)
        }
    }

    private fun shapeBody() {
        val tailX = spineX[steps]
        val tailY = spineY[steps]
        body.rewind()
        body.moveTo(spineX[0], spineY[0] - halfWidth[0])
        for (i in 1..steps) body.lineTo(spineX[i], spineY[i] - halfWidth[i])
        body.quadraticTo(tailX - Motion.TAIL_SHOULDER, tailY - Motion.TAIL_WIDTH, tailX - Motion.TAIL_LENGTH, tailY)
        body.quadraticTo(tailX - Motion.TAIL_SHOULDER, tailY + Motion.TAIL_WIDTH, tailX, tailY + halfWidth[steps])
        for (i in steps downTo 0) body.lineTo(spineX[i], spineY[i] + halfWidth[i])
        body.quadraticTo(Motion.SNOUT, spineY[0], spineX[0], spineY[0] - halfWidth[0])
        body.close()
    }

    private fun shapeDorsal() {
        dorsal.rewind()
        dorsal.moveTo(spineX[DORSAL_FROM], spineY[DORSAL_FROM])
        for (i in DORSAL_FROM + 1..DORSAL_TO) dorsal.lineTo(spineX[i], spineY[i])
    }

    private fun shapeFin(
        side: Float,
        beat: Float,
    ) {
        val x = spineX[FIN_AT]
        val y = spineY[FIN_AT]
        val half = halfWidth[FIN_AT]
        fins.moveTo(x + 0.04f, y + side * half * 0.8f)
        fins.quadraticTo(x + 0.01f, y + side * (0.19f + beat), x - 0.09f, y + side * (0.17f + beat))
        fins.quadraticTo(x - 0.05f, y + side * 0.1f, x - 0.05f, y + side * half * 0.7f)
        fins.close()
    }

    private fun shapeBarbels(
        side: Float,
        wave: Float,
    ) {
        for (i in SilureShape.barbelLengths.indices) {
            val reach = SilureShape.barbelLengths[i]
            val spread = SilureShape.barbelSpreads[i]
            val sway = sin(wave * Motion.BARBEL_RATE + spread * 20f) * Motion.FIN_BEAT
            barbels.moveTo(-0.005f, spineY[0] + side * 0.04f)
            barbels.quadraticTo(reach * 0.6f, side * spread * 0.4f, reach, side * (spread + sway))
        }
    }

    private fun DrawScope.swim(
        at: Offset,
        heading: Float,
        length: Float,
        alpha: Float,
        barbelStroke: Stroke,
    ) {
        val degrees = heading * HALF_TURN / PI.toFloat()
        // Son ombre au fond du bac, décalée : elle dit la profondeur.
        withTransform({
            translate(at.x + length * Motion.SHADOW_X, at.y + length * Motion.SHADOW_Y)
            rotate(degrees, Offset.Zero)
            scale(length, length, Offset.Zero)
        }) { drawPath(body, BrandColorTokens.fishShadow, alpha * Motion.SHADOW_ALPHA) }
        withTransform({
            translate(at.x, at.y)
            rotate(degrees, Offset.Zero)
            scale(length, length, Offset.Zero)
        }) {
            drawPath(fins, BrandColorTokens.fishFin, alpha)
            drawPath(body, back, alpha)
            drawPath(dorsal, BrandColorTokens.fishFin, alpha, dorsalStroke)
            drawPath(barbels, BrandColorTokens.fishBarbel, alpha * Motion.BARBEL_ALPHA, barbelStroke)
            val eye = maxOf(Motion.EYE_SIZE, 1f / length)
            for (side in SIDES) {
                drawCircle(BrandColorTokens.foam, eye, Offset(-Motion.EYE_X, spineY[1] + side * Motion.EYE_Y), alpha * Motion.EYE_ALPHA)
            }
        }
    }

    private companion object {
        const val MIN_STRENGTH = 0.01f
        const val MILLIS = 1_000f
        const val HALF_TURN = 180f
        const val MIDDLE = 0.5f
        const val BACK_HALF_HEIGHT = 0.1f

        /** Le long de l'échine : la nageoire du dos, puis les nageoires des flancs. */
        const val DORSAL_FROM = 9
        const val DORSAL_TO = 24
        const val FIN_AT = 6
        val SIDES = floatArrayOf(-1f, 1f)

        /** Le même angle, ramené entre −π et π : on tourne par le plus court. */
        fun shortest(angle: Float): Float {
            val turned = angle % TAU
            return when {
                turned > PI -> turned - TAU
                turned < -PI -> turned + TAU
                else -> turned
            }
        }
    }
}
