package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.IntSize
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.lerp
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** Où se posent l'icône et la goutte, mesurés sur la mise en page réelle (en px de l'écran d'ouverture). */
internal data class OpeningAnchors(
    val slot: Offset,
    val slotDiameter: Float,
    val dot: Offset,
    val dotSize: Float,
) {
    /** Les mêmes places, le point du i décalé de [lift] px vers le bas : la goutte suit la lettre qui bouge. */
    fun lifted(lift: Float): OpeningAnchors = copy(dot = dot.copy(y = dot.y + lift))
}

/**
 * Le décor de l'écran d'ouverture : fond, halo, caustiques, bulles, ondes, icône et goutte. Il garde les
 * particules, semées une fois par taille d'écran (pseudo-aléa stable : rejouer donne la même image), et la
 * texture basse résolution des caustiques, le repli dessiné de l'AGSL.
 */
internal class GoutteDrawing(
    /** La taille d'écran du décor : une autre taille, ou une autre icône, demande un autre décor. */
    val size: Size,
    val iconPx: Float,
) {
    private val unit = iconPx / ICON_UNITS
    private val center = Offset(size.width / 2, size.height / 2)
    private val diagonal = hypot(size.width, size.height)
    private val bubbles = seedBubbles(size, iconPx, unit)
    private val causticsSize =
        IntSize(
            ceil(size.width / (unit * CAUSTIC_CELL_UNITS)).toInt().coerceAtLeast(1),
            ceil(size.height / (unit * CAUSTIC_CELL_UNITS)).toInt().coerceAtLeast(1),
        )
    private val causticsImage by lazy { ImageBitmap(causticsSize.width, causticsSize.height) }
    private val causticsScope = CanvasDrawScope()

    /** L'image du splash système : fond uni, icône au centre. */
    fun DrawScope.system() {
        background(glow = 0f)
        mark(center, iconPx)
    }

    /** La composition finale, d'un coup (mouvement réduit). */
    fun DrawScope.still(anchors: OpeningAnchors) {
        background(glow = 0f)
        mark(anchors.slot, anchors.slotDiameter)
        drop(anchors.dot, anchors.dotSize)
    }

    /**
     * Le concept joué à la part [u] ; [timeMillis] anime ce qui vit (caustiques, bulles) ; [anchors] porte
     * déjà le décalage du i (voir [OpeningAnchors.lifted]), pour que la goutte suive la lettre ; [holdMillis]
     * allume le sonar d'attente.
     */
    fun DrawScope.play(
        choreography: GoutteChoreography,
        anchors: OpeningAnchors,
        u: Float,
        timeMillis: Long,
        holdMillis: Long?,
    ) {
        background(choreography.glow(u))
        caustics(timeMillis, choreography.caustics(u))
        bubbles(timeMillis, choreography.bubbles(u))
        choreography.rings(u).forEach { p ->
            if (p > 0f && p < 1f) {
                ring(center, lerp(iconPx / 2, diagonal * RING_REACH, Easings.slowEffects(p)), RING_ALPHA * (1 - p) * (1 - p))
            }
        }
        val m = choreography.mark(u)
        mark(
            Offset(lerp(center.x, anchors.slot.x, m), lerp(center.y, anchors.slot.y, m)),
            lerp(iconPx, anchors.slotDiameter, m),
        )
        val dot = anchors.dot
        val fall = choreography.fall(u)
        val impact = choreography.impact(u)
        when {
            fall > 0f && fall < 1f -> {
                val g = fall * fall
                drop(
                    Offset(dot.x, lerp(-anchors.dotSize * 2, dot.y, g)),
                    anchors.dotSize,
                    scaleX = 1 - FALL_NARROW * fall,
                    scaleY = 1 + FALL_STRETCH * fall,
                )
            }

            fall >= 1f -> {
                val squash = sin(impact * PI.toFloat()) * (1 - impact) * SQUASH
                drop(dot, anchors.dotSize, alpha = choreography.dropAlpha(u), scaleX = 1 + squash, scaleY = 1 - squash)
                if (impact > 0f && impact < 1f) {
                    ring(
                        dot.copy(y = dot.y + anchors.dotSize * SPLASH_DROP),
                        lerp(anchors.dotSize * SPLASH_FROM, anchors.dotSize * SPLASH_TO, Easings.slowEffects(impact)),
                        SPLASH_ALPHA * (1 - impact),
                        flatten = SPLASH_FLATTEN,
                    )
                    glint(dot, anchors.dotSize * GLINT_REACH, GLINT_ALPHA * (1 - impact))
                }
            }
        }
        if (holdMillis != null) sonar(anchors, holdMillis)
    }

    /** L'attente vivante : un sonar lent part de l'icône, il dit « je travaille ». */
    private fun DrawScope.sonar(
        anchors: OpeningAnchors,
        holdMillis: Long,
    ) {
        val period = MotionTokens.Splash.HOLD_PULSE_MS
        val p = (holdMillis % period).toFloat() / period
        ring(
            anchors.slot,
            lerp(anchors.slotDiameter / 2, anchors.slotDiameter * SONAR_REACH, Easings.slowEffects(p)),
            SONAR_ALPHA * (1 - p),
        )
    }

    /** Le halo, construit une fois par taille d'écran : chaque image ne fait que varier son opacité. */
    private val glowBrush =
        Brush.radialGradient(
            colors = listOf(BrandColorTokens.water.copy(alpha = GLOW_ALPHA), BrandColorTokens.water.copy(alpha = 0f)),
            center = Offset(center.x, center.y * GLOW_HEIGHT),
            radius = diagonal * GLOW_REACH,
        )

    private fun DrawScope.background(glow: Float) {
        drawRect(BrandColorTokens.deepWater)
        if (glow > 0f) drawRect(glowBrush, alpha = glow.coerceIn(0f, 1f))
    }

    private fun DrawScope.caustics(
        timeMillis: Long,
        strength: Float,
    ) {
        if (strength <= MIN_STRENGTH) return
        val seconds = timeMillis / MILLIS
        val foam = BrandColorTokens.foam
        causticsScope.draw(
            this,
            layoutDirection,
            Canvas(causticsImage),
            Size(causticsSize.width.toFloat(), causticsSize.height.toFloat()),
        ) {
            for (j in 0 until causticsSize.height) {
                for (i in 0 until causticsSize.width) {
                    val x = i * CAUSTIC_STEP
                    val y = j * CAUSTIC_STEP
                    val v =
                        sin(x * 0.9f + seconds * 1.1f) + sin(y * 0.7f - seconds * 0.8f) + sin((x + y) * 0.5f + seconds * 1.3f) +
                            sin(hypot(x - 4f, y - 7f) * 0.8f - seconds * 1.7f)
                    val light = (1 - abs(sin(v * 1.1f))).pow(CAUSTIC_SHARPNESS)
                    drawRect(foam.copy(alpha = light * strength), Offset(i.toFloat(), j.toFloat()), Size(1f, 1f), blendMode = BlendMode.Src)
                }
            }
        }
        drawImage(
            causticsImage,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            filterQuality = FilterQuality.Low,
        )
    }

    private fun DrawScope.bubbles(
        timeMillis: Long,
        strength: Float,
    ) {
        if (strength <= MIN_STRENGTH) return
        val t = timeMillis.toFloat()
        bubbles.forEach { b ->
            val travel = t * b.speed * b.depth * density
            val y = ((b.y - travel) % size.height + size.height) % size.height
            val x = b.x + sin(t / BUBBLE_SWAY_MS + b.phase) * unit * BUBBLE_SWAY * b.depth
            val r = b.radius * b.depth
            val alpha = strength * BUBBLE_ALPHA * b.depth
            drawCircle(BrandColorTokens.foam.copy(alpha = alpha), r, Offset(x, y), style = Stroke(unit * BUBBLE_STROKE))
            drawCircle(
                BrandColorTokens.foam.copy(alpha = alpha * BUBBLE_SHINE),
                r * BUBBLE_SHINE_SIZE,
                Offset(x - r * BUBBLE_SHINE_SHIFT, y - r * BUBBLE_SHINE_SHIFT),
            )
        }
    }

    private fun DrawScope.ring(
        at: Offset,
        radius: Float,
        alpha: Float,
        flatten: Float = 1f,
    ) {
        if (alpha <= 0f || radius <= 0f) return
        val a = alpha.coerceIn(0f, 1f)
        drawOval(
            BrandColorTokens.foam.copy(alpha = a),
            Offset(at.x - radius, at.y - radius * flatten),
            Size(radius * 2, radius * 2 * flatten),
            style = Stroke(unit * RING_STROKE),
        )
        val inner = radius * RING_INNER
        drawOval(
            BrandColorTokens.foam.copy(alpha = a * RING_INNER_ALPHA),
            Offset(at.x - inner, at.y - inner * flatten),
            Size(inner * 2, inner * 2 * flatten),
            style = Stroke(unit * RING_INNER_STROKE),
        )
    }

    private fun DrawScope.glint(
        at: Offset,
        radius: Float,
        alpha: Float,
    ) {
        if (alpha <= 0f || radius <= 0f) return
        drawCircle(
            Brush.radialGradient(
                listOf(BrandColorTokens.gold.copy(alpha = alpha.coerceIn(0f, 1f)), BrandColorTokens.gold.copy(alpha = 0f)),
                center = at,
                radius = radius,
            ),
            radius,
            at,
            blendMode = BlendMode.Plus,
        )
    }

    /** Le monogramme (identite/icones/b-monogramme.svg) : disque de marque, P creux, queue d'or. */
    private fun DrawScope.mark(
        at: Offset,
        diameter: Float,
    ) {
        if (diameter <= 0f) return
        drawCircle(BrandColorTokens.mark, diameter / 2, at)
        val s = diameter / ICON_CIRCLE * MONOGRAM_SCALE
        translate(at.x - ICON_BOX / 2 * s, at.y - ICON_BOX / 2 * s) {
            scale(s, s, pivot = Offset.Zero) {
                drawPath(Monogram.letter, BrandColorTokens.onMark)
                drawPath(Monogram.tail, BrandColorTokens.gold)
            }
        }
    }

    /** Le point du i : le carré arrondi pivoté du logotype, pointe en bas (identite.md §3). */
    private fun DrawScope.drop(
        at: Offset,
        side: Float,
        alpha: Float = 1f,
        scaleX: Float = 1f,
        scaleY: Float = 1f,
    ) {
        if (alpha <= 0f || side <= 0f) return
        val half = side / 2
        val path =
            Path().apply {
                addRoundRect(
                    RoundRect(
                        left = -half,
                        top = -half,
                        right = half,
                        bottom = half,
                        topLeftCornerRadius = CornerRadius(half),
                        topRightCornerRadius = CornerRadius(half),
                        bottomRightCornerRadius = CornerRadius(half),
                        bottomLeftCornerRadius = CornerRadius.Zero,
                    ),
                )
            }
        translate(at.x, at.y) {
            scale(scaleX, scaleY, pivot = Offset.Zero) {
                rotate(DROP_ROTATION, pivot = Offset.Zero) {
                    drawPath(path, BrandColorTokens.gold, alpha = alpha.coerceIn(0f, 1f))
                }
            }
        }
    }

    private class Bubble(
        val x: Float,
        val y: Float,
        val radius: Float,
        val speed: Float,
        val phase: Float,
        val depth: Float,
    )

    private object Monogram {
        val letter: Path =
            PathParser()
                .parsePathString(
                    "M32 40a6 6 0 0 1 6-6h14c13 0 22 8 22 19s-9 19-22 19h-8v8a6 6 0 0 1-12 0zM52 46a7 7 0 1 0 0 14 7 7 0 1 0 0-14z",
                ).toPath()
                .apply { fillType = PathFillType.EvenOdd }
        val tail: Path = PathParser().parsePathString("M74 53l9-7v14z").toPath()
    }

    private companion object {
        /** Le pas de l'icône adaptative : la boîte de 108, le cercle visible de 72, le monogramme à 84 %. */
        const val ICON_BOX = 108f
        const val ICON_CIRCLE = 72f
        const val MONOGRAM_SCALE = 0.84f

        /** L'unité du décor : l'icône du splash en compte 80. */
        const val ICON_UNITS = 80f
        const val MILLIS = 1000f
        const val MIN_STRENGTH = 0.01f
        const val DROP_ROTATION = -45f

        const val GLOW_HEIGHT = 0.85f
        const val GLOW_ALPHA = 0.45f
        const val GLOW_REACH = 0.55f

        const val CAUSTIC_CELL_UNITS = 2.5f
        const val CAUSTIC_STEP = 0.2f
        const val CAUSTIC_SHARPNESS = 3.5f

        const val BUBBLE_DENSITY = 0.32f
        const val BUBBLE_SPEED_MIN = 0.02f
        const val BUBBLE_SPEED_RANGE = 0.05f
        const val BUBBLE_DEPTH_MIN = 0.4f
        const val BUBBLE_SWAY_MS = 600f
        const val BUBBLE_SWAY = 3f
        const val BUBBLE_ALPHA = 0.55f
        const val BUBBLE_STROKE = 0.35f
        const val BUBBLE_SHINE = 0.6f
        const val BUBBLE_SHINE_SIZE = 0.25f
        const val BUBBLE_SHINE_SHIFT = 0.3f

        const val RING_REACH = 0.6f
        const val RING_ALPHA = 0.55f
        const val RING_STROKE = 0.5f
        const val RING_INNER = 0.9f
        const val RING_INNER_ALPHA = 0.45f
        const val RING_INNER_STROKE = 0.2f

        const val FALL_NARROW = 0.15f
        const val FALL_STRETCH = 0.45f
        const val SQUASH = 0.35f
        const val SPLASH_DROP = 0.4f
        const val SPLASH_FROM = 0.6f
        const val SPLASH_TO = 5f
        const val SPLASH_ALPHA = 0.8f
        const val SPLASH_FLATTEN = 0.32f
        const val GLINT_REACH = 4f
        const val GLINT_ALPHA = 0.6f

        const val SONAR_REACH = 2.2f
        const val SONAR_ALPHA = 0.5f

        /** Les bulles, semées une fois par taille d'écran : leur nombre suit la surface. */
        private fun seedBubbles(
            size: Size,
            iconPx: Float,
            unit: Float,
        ): List<Bubble> {
            val count = (size.width * size.height / (iconPx * iconPx * BUBBLE_DENSITY)).roundToInt()
            return List(count) { i ->
                Bubble(
                    x = random(i) * size.width,
                    y = random(i + 99) * size.height,
                    radius = unit * (1 + random(i + 7) * 3),
                    speed = BUBBLE_SPEED_MIN + random(i + 3) * BUBBLE_SPEED_RANGE,
                    phase = random(i + 5) * GoutteChoreography.TAU,
                    depth = BUBBLE_DEPTH_MIN + random(i + 11) * (1 - BUBBLE_DEPTH_MIN),
                )
            }
        }

        /** Pseudo-aléa stable, le même que la référence jouable. */
        fun random(i: Int): Float {
            val x = sin(i * 127.1 + 311.7) * 43758.5453
            return (x - floor(x)).toFloat()
        }
    }
}

/** Le rayon qui couvre tout l'écran depuis [from] : la fin du dévoilement en cercle. */
internal fun Size.farthestCorner(from: Offset): Float =
    max(
        max(hypot(from.x, from.y), hypot(width - from.x, from.y)),
        max(hypot(from.x, height - from.y), hypot(width - from.x, height - from.y)),
    )

/** Une couleur sans importance : le dévoilement efface (BlendMode.Clear), il ne peint pas. */
internal val Cutout: Color = Color.Transparent
