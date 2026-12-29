package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Vivier
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Le silure vu de côté (ADR-016), tracé de la maquette `trois-directions.html`. Les tracés sont lus une fois ; chaque image ne
 * fait que les placer.
 */
internal class SideSilure {
    private val tail = path("M8 20C-6 4-18 6-20 20c2 14 14 16 28 0z")
    private val fins = path("M22 12C40-2 74 0 92 10z M20 28c14 11 34 10 48 3z")
    private val body = path("M0 20C12 8 60 6 92 8c18 1 32 6 33 12-1 7-15 12-33 12C60 33 14 31 0 20z")
    private val pectoral = path("M90 29c-4 8-10 11-15 10 2-5 4-8 6-11z")
    private val barbels = path("M122 17c8-1 13-6 19-12M124 20c8 0 13 2 19 0M122 24c6 2 9 7 15 9M117 27c3 4 4 9 9 12")
    private val barbelStroke = Stroke(1.8f, cap = StrokeCap.Round)

    /**
     * Le silure à sa place au tour [turn], dans [water].
     *
     * @param place son rang parmi les silures du décor : sa hauteur, sa phase et sa taille en dépendent.
     * @param height sa hauteur dans l'eau, de 0 à 1. Il ne sort jamais de [water] par les côtés.
     */
    fun DrawScope.swim(
        place: Place,
        turn: Float,
        water: Rect,
        look: Look,
        height: Float = place.height,
    ) {
        val length = look.length * place.size
        val color = look.color
        val alpha = look.alpha
        val angle = TAU * (turn + place.phase)
        val reach = ((water.width - length) / 2f).coerceAtLeast(0f) * Vivier.REACH
        val at =
            Offset(
                water.center.x + sin(angle) * reach,
                water.top + water.height * (height + Vivier.BOB * sin(2 * angle)),
            )
        // Il se retourne au bout de sa course : son corps se resserre, puis s'ouvre de l'autre côté.
        val facing = (cos(angle) * Vivier.TURN_SHARPNESS).coerceIn(-1f, 1f)
        val beat = 1f - Vivier.TAIL_SQUEEZE * (1f - cos(TAU * Vivier.TAIL_BEATS * turn)) / 2f
        val unit = length / LENGTH
        withTransform({
            translate(at.x, at.y)
            scale(unit * facing, unit, Offset.Zero)
            translate(-CENTER_X, -CENTER_Y)
        }) {
            withTransform({ scale(beat, 1f, Offset(TAIL_ROOT, CENTER_Y)) }) { drawPath(tail, color, alpha) }
            drawPath(fins, color, alpha * TankTwin.FISH_FIN_OPACITY)
            drawPath(body, color, alpha)
            drawPath(pectoral, color, alpha)
            drawPath(barbels, color, alpha, barbelStroke)
            drawCircle(look.eye, EYE_RADIUS, Offset(EYE_X, EYE_Y), alpha)
        }
    }

    /** L'allure des silures d'un dessin ; [length] est celle du plus grand, moustaches comprises, en pixels. */
    class Look(
        val length: Float,
        val color: Color,
        val eye: Color,
        val alpha: Float = 1f,
    )

    /** Une place du décor. Le nombre de places est constant : il ne dit rien d'un effectif. */
    enum class Place(
        val phase: Float,
        val height: Float,
        val size: Float,
    ) {
        Upper(phase = 0.06f, height = 0.32f, size = 1f),
        Lower(phase = 0.6f, height = 0.7f, size = 0.8f),
    }

    companion object {
        /** La boîte du tracé : longueur, hauteur et centre du corps. */
        private const val LENGTH = 168f
        private const val HEIGHT = 48f
        private const val CENTER_X = 60f
        private const val CENTER_Y = 20f
        private const val TAIL_ROOT = 4f
        private const val EYE_X = 111f
        private const val EYE_Y = 15f
        private const val EYE_RADIUS = 2f
        private const val TAU = 2 * PI.toFloat()

        /** La hauteur d'un silure, en part de sa longueur. */
        const val ASPECT: Float = HEIGHT / LENGTH

        private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
    }
}
