package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.color.PiscaTankColors
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Vivier
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin
import kotlin.math.PI
import kotlin.math.sin

/** Un bac prêt à dessiner : tracés, traits et dégradé sont gardés tant que sa forme, sa taille et ses couleurs ne changent pas. */
internal class TankDrawing(
    outline: TankOutline,
    private val material: TankMaterial,
    private val colors: PiscaTankColors,
    private val silure: SideSilure,
    size: Size,
    density: Density,
) {
    private val shape = outline.known
    private val geometry = TankGeometry.of(outline, size, density)
    private val water = geometry.water
    private val lip = geometry.lip
    private val rimTop = water.top - geometry.rim
    private val wallColor = colors.of(material)
    private val wall = with(density) { material.thickness().toPx() }
    private val detail = with(density) { TankTwin.detail.toPx() }
    private val mesh = with(density) { TankTwin.mesh.toPx() }
    private val corner = with(density) { TankTwin.bank.toPx() }

    /** Où ils nagent : sous l'ellipse de la surface, qui passe devant l'eau d'un bac rond. */
    private val swim = if (shape is TankOutline.Round) Rect(water.left, water.top + lip, water.right, water.bottom + lip) else water
    private val fishLength =
        minOf(
            water.width * TankTwin.FISH_WIDTH_SHARE,
            water.height * TankTwin.FISH_HEIGHT_SHARE / SideSilure.ASPECT,
            with(density) { TankTwin.maxFish.toPx() },
        )
    private val look = look(1f)
    private val bubble = with(density) { TankTwin.bubble.toPx() }

    private val face = facePath(water)
    private val surface = openingPath(water.top)
    private val opening = openingPath(rimTop)
    private val inner = innerPath()
    private val side = sidePath()
    private val gradient = Brush.verticalGradient(listOf(colors.shallow, colors.depth), startY = water.top, endY = water.bottom + lip)
    private val sideStroke = sideStroke()
    private val rimStroke = Stroke(minOf(wall, with(density) { TankTwin.wallThin.toPx() }) * TankTwin.RIM_SHARE, join = StrokeJoin.Round)

    /** @param life la présence des silures : 1 dans un bac qui a un lot, 0 dans une eau seule, entre les deux pendant le fondu. */
    fun DrawScope.draw(
        turn: Float,
        life: Float = 1f,
    ) {
        drawPath(inner, wallColor, TankTwin.INNER_WALL_OPACITY)
        drawPath(face, gradient)
        if (shape == TankOutline.Unknown) {
            drawLine(colors.shine, water.topLeft, water.topRight, detail * 2, StrokeCap.Round)
        } else {
            drawPath(surface, colors.shine)
            glints(turn)
        }
        clipPath(face) {
            if (life < 1f) bubbles(turn, 1f - life)
            if (life > 0f) fish(turn, life)
            if (material == TankMaterial.Cage && shape != TankOutline.Unknown) net()
        }
        drawPath(side, wallColor, style = sideStroke)
        if (shape != TankOutline.Unknown) {
            drawPath(opening, wallColor, style = rimStroke)
            texture()
        }
    }

    private fun look(alpha: Float) = SideSilure.Look(fishLength, colors.fish, colors.shine, alpha)

    private fun DrawScope.fish(
        turn: Float,
        life: Float,
    ) {
        val shown = if (life < 1f) look(life) else look
        for (place in SideSilure.Place.entries) {
            with(silure) { swim(place, turn, swim, shown) }
        }
    }

    /** Les bulles d'une eau seule : elles montent du fond et s'effacent avant la surface. L'image à 1 est celle à 0. */
    private fun DrawScope.bubbles(
        turn: Float,
        presence: Float,
    ) {
        for (i in 0 until Vivier.BUBBLES) {
            val rise = (turn * Vivier.BUBBLE_RISES + i.toFloat() / Vivier.BUBBLES) % 1f
            // Des colonnes prises dans le désordre, sinon les bulles dessinent une diagonale.
            val column = (i * 2 % Vivier.BUBBLES + 0.5f) / Vivier.BUBBLES
            val at = Offset(swim.left + swim.width * column, swim.bottom - swim.height * rise)
            val radius = bubble * (if (i % 2 == 0) 1f else 0.6f)
            drawCircle(colors.shine, radius, at, sin(PI.toFloat() * rise) * presence * TankTwin.BUBBLE_OPACITY)
        }
    }

    /** Deux reflets glissent sur la surface : l'eau respire. */
    private fun DrawScope.glints(turn: Float) {
        for (i in 0 until Vivier.GLINTS) {
            val sway = sin(2 * PI.toFloat() * (turn + i.toFloat() / Vivier.GLINTS)) * water.width * Vivier.GLINT_SWAY
            val x = water.left + water.width * (0.35f + 0.3f * i) + sway
            val y = water.top - lip * (if (shape is TankOutline.Round) 0.3f - 0.6f * i else 0.3f + 0.35f * i)
            val half = water.width * TankTwin.GLINT_LENGTH
            drawLine(colors.shallow, Offset(x - half, y), Offset(x + half, y), detail, StrokeCap.Round)
        }
    }

    private fun DrawScope.net() {
        var x = water.left - water.height - lip
        while (x < water.right) {
            val reach = water.height + lip
            drawLine(wallColor, Offset(x, water.top), Offset(x + reach, water.top + reach), detail, alpha = TankTwin.NET_OPACITY)
            drawLine(wallColor, Offset(x + reach, water.top), Offset(x, water.top + reach), detail, alpha = TankTwin.NET_OPACITY)
            x += mesh
        }
    }

    /** Ce qui dit la matière en plus de la couleur (ENF-5.6) : plis, cannelures, herbe, flotteurs. Le béton l'a dans son trait. */
    private fun DrawScope.texture() {
        when (material) {
            TankMaterial.Tarp -> {
                eachAlongRim { x ->
                    drawLine(wallColor, Offset(x, rimTop + backOf(x)), Offset(x, water.top + backOf(x)), detail)
                }
            }

            TankMaterial.Concrete -> {}

            TankMaterial.Plastic -> {
                for (x in listOf(water.left - wall * RIB_AT, water.right + wall * RIB_AT)) {
                    drawLine(wallColor, Offset(x, rimTop + wall), Offset(x, water.bottom - corner), detail * 2, StrokeCap.Round)
                }
            }

            TankMaterial.Pond -> {
                for (x in listOf(water.left - wall / 2, water.right + wall / 2)) {
                    for (lean in GRASS) {
                        drawLine(
                            wallColor,
                            Offset(x + lean * wall / 3, rimTop),
                            Offset(x + lean * wall * 0.7f, rimTop - wall * 0.75f),
                            detail * 1.5f,
                            StrokeCap.Round,
                        )
                    }
                }
            }

            TankMaterial.Cage -> {
                eachAlongRim(ends = true) { x -> drawCircle(wallColor, detail * FLOAT_RADIUS, Offset(x, rimTop + backOf(x))) }
            }
        }
    }

    /** Le bord du fond, au-dessus de [x] : l'arrière de l'ellipse d'un bac rond, ou la ligne arrière d'un bac rectangulaire. */
    private fun backOf(x: Float): Float =
        if (shape is TankOutline.Round) {
            val part = ((x - water.center.x) / (water.width / 2)).coerceIn(-1f, 1f)
            -lip * kotlin.math.sqrt(1 - part * part)
        } else {
            -lip
        }

    private inline fun eachAlongRim(
        ends: Boolean = false,
        block: (Float) -> Unit,
    ) {
        val inset = if (shape is TankOutline.Round) 0f else lip
        val from = water.left + inset
        val span = water.width - 2 * inset
        val steps = (span / (mesh * RIM_STEP)).toInt().coerceAtLeast(2)
        for (i in (if (ends) 0..steps else 1 until steps)) block(from + span * i / steps)
    }

    private fun sideStroke(): Stroke =
        when {
            shape == TankOutline.Unknown -> {
                Stroke(
                    wall.coerceAtMost(corner / 3),
                    cap = StrokeCap.Round,
                    pathEffect =
                        PathEffect.dashPathEffect(
                            floatArrayOf(
                                mesh * 0.7f,
                                mesh * 0.9f,
                            ),
                        ),
                )
            }

            material == TankMaterial.Concrete -> {
                Stroke(wall, pathEffect = PathEffect.dashPathEffect(floatArrayOf(mesh * 1.6f, detail * 1.5f)))
            }

            material == TankMaterial.Pond || material == TankMaterial.Plastic -> {
                Stroke(wall, cap = StrokeCap.Round, join = StrokeJoin.Round)
            }

            else -> {
                Stroke(wall, join = StrokeJoin.Miter)
            }
        }

    /** La face de l'eau : droite, ronde en bas pour un bac rond, aux coins adoucis si la forme est inconnue. */
    private fun facePath(at: Rect): Path =
        Path().apply {
            when (shape) {
                is TankOutline.Round -> {
                    moveTo(at.left, at.top)
                    lineTo(at.left, at.bottom)
                    arcTo(Rect(at.left, at.bottom - lip, at.right, at.bottom + lip), 180f, -180f, false)
                    lineTo(at.right, at.top)
                    // L'ellipse de la surface passe devant : la face commence sous elle.
                    arcTo(Rect(at.left, at.top - lip, at.right, at.top + lip), 0f, 180f, false)
                    close()
                }

                is TankOutline.Rectangular -> {
                    addRect(at)
                }

                TankOutline.Unknown -> {
                    val soft = CornerRadius(corner)
                    addRoundRect(RoundRect(at, bottomLeft = soft, bottomRight = soft))
                }
            }
        }

    /** Une ouverture horizontale à la hauteur [y] : la surface de l'eau, ou le bord. */
    private fun openingPath(y: Float): Path =
        Path().apply {
            if (shape is TankOutline.Round) {
                addOval(Rect(water.left, y - lip, water.right, y + lip))
            } else {
                moveTo(water.left, y)
                lineTo(water.left + lip, y - lip)
                lineTo(water.right - lip, y - lip)
                lineTo(water.right, y)
                close()
            }
        }

    /** L'intérieur du bord, au-dessus de l'eau. */
    private fun innerPath(): Path =
        Path().apply {
            if (shape == TankOutline.Unknown) return@apply
            moveTo(water.left, water.top)
            lineTo(water.left, rimTop)
            if (shape is TankOutline.Round) {
                arcTo(Rect(water.left, rimTop - lip, water.right, rimTop + lip), 180f, 180f, false)
            } else {
                lineTo(water.left + lip, rimTop - lip)
                lineTo(water.right - lip, rimTop - lip)
                lineTo(water.right, rimTop)
            }
            lineTo(water.right, water.top)
            close()
        }

    /** Le bord et le fond, en un trait qui longe l'eau par l'extérieur. */
    private fun sidePath(): Path {
        val out = if (shape == TankOutline.Unknown) 0f else wall / 2
        val left = water.left - out
        val right = water.right + out
        val bottom = water.bottom + out
        return Path().apply {
            moveTo(left, rimTop)
            when (shape) {
                is TankOutline.Round -> {
                    lineTo(left, water.bottom)
                    arcTo(Rect(left, water.bottom - lip - out, right, water.bottom + lip + out), 180f, -180f, false)
                }

                is TankOutline.Rectangular -> {
                    lineTo(left, bottom)
                    lineTo(right, bottom)
                }

                TankOutline.Unknown -> {
                    lineTo(left, bottom - corner)
                    quadraticTo(left, bottom, left + corner, bottom)
                    lineTo(right - corner, bottom)
                    quadraticTo(right, bottom, right, bottom - corner)
                }
            }
            lineTo(right, rimTop)
        }
    }

    private companion object {
        const val RIM_STEP = 1.6f
        const val RIB_AT = 1.6f
        const val FLOAT_RADIUS = 3.2f
        val GRASS = floatArrayOf(-1f, 0f, 1f)

        fun TankMaterial.thickness() =
            when (this) {
                TankMaterial.Tarp, TankMaterial.Plastic -> TankTwin.wallThin
                TankMaterial.Concrete -> TankTwin.wallThick
                TankMaterial.Pond -> TankTwin.bank
                TankMaterial.Cage -> TankTwin.net
            }

        fun PiscaTankColors.of(material: TankMaterial): Color =
            when (material) {
                TankMaterial.Tarp -> tarp
                TankMaterial.Concrete -> concrete
                TankMaterial.Plastic -> plastic
                TankMaterial.Pond -> pond
                TankMaterial.Cage -> cage
            }
    }
}
