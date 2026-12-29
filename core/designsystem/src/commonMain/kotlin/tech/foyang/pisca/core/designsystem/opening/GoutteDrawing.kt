package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import tech.foyang.pisca.core.designsystem.opening.GoutteChoreography.Companion.lerp
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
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
    private val unit = iconPx / Goutte.ICON_UNITS
    private val center = Offset(size.width / 2, size.height / 2)
    private val diagonal = hypot(size.width, size.height)
    private val bubbles = seedBubbles(size, iconPx, unit)
    private val caustics = Caustics(size, unit)
    private val frames = FrameWatch()
    private val silures = SilureDrawing(size)

    // Ce qui se dessine à chaque image est construit ici, une fois par taille d'écran (identite.md §5.5).
    private val bubbleStroke = Stroke(unit * Goutte.BUBBLE_STROKE)
    private val ringStroke = Stroke(unit * Goutte.RING_STROKE)
    private val ringInnerStroke = Stroke(unit * Goutte.RING_INNER_STROKE)

    /** L'éclat, sur un rayon de 1 : chaque image ne fait que le placer, l'agrandir et varier son opacité. */
    private val glintBrush = Brush.radialGradient(listOf(BrandColorTokens.gold, BrandColorTokens.gold.copy(alpha = 0f)), Offset.Zero, 1f)

    /** Le point du i, de côté 1, pointe en bas une fois pivoté. */
    private val dropPath =
        Path().apply {
            addRoundRect(
                RoundRect(
                    left = -HALF,
                    top = -HALF,
                    right = HALF,
                    bottom = HALF,
                    topLeftCornerRadius = CornerRadius(HALF),
                    topRightCornerRadius = CornerRadius(HALF),
                    bottomRightCornerRadius = CornerRadius(HALF),
                    bottomLeftCornerRadius = CornerRadius.Zero,
                ),
            )
        }

    /** Les caustiques se sont éteintes : l'appareil a perdu des images. */
    val causticsDropped: Boolean get() = frames.causticsDropped

    /** L'image du splash système : fond uni, icône au centre. */
    fun DrawScope.system() {
        background(glow = 0f)
        mark(center, iconPx)
    }

    /** La composition finale, d'un coup (mouvement réduit). */
    fun DrawScope.still(anchors: OpeningAnchors) {
        background(glow = 0f)
        // La même composition, immobile : les silures d'un instant choisi, avant leur fuite.
        with(silures) { draw(MotionTokens.Silures.STILL_MS.toFloat(), strength = 1f, scatter = 0f, from = anchors.dot) }
        mark(anchors.slot, anchors.slotDiameter)
        drop(anchors.dot, anchors.dotSize)
    }

    /**
     * Le concept joué à la part [u], à l'instant [time] ; [anchors] porte déjà le décalage du i (voir
     * [OpeningAnchors.lifted]), pour que la goutte suive la lettre.
     */
    fun DrawScope.play(
        choreography: GoutteChoreography,
        anchors: OpeningAnchors,
        u: Float,
        time: GoutteTime,
    ) {
        frames.watch(time.nowMillis)
        background(choreography.glow(u))
        if (!frames.causticsDropped) {
            with(caustics) { draw(time.nowMillis, choreography.caustics(u), frozen = time.holdMillis != null) }
        }
        // Sous les bulles, l'icône et les textes.
        with(silures) {
            draw(
                choreography.siluresStartMillis + time.playedMillis.toFloat(),
                choreography.silures(u) * frames.siluresPresence(time.nowMillis),
                choreography.scatter(u),
                anchors.dot,
            )
        }
        bubbles(time.nowMillis, choreography.bubbles(u))
        choreography.rings(u).forEach { p ->
            if (p > 0f && p < 1f) {
                ring(center, lerp(iconPx / 2, diagonal * Goutte.RING_REACH, Easings.slowEffects(p)), Goutte.RING_ALPHA * (1 - p) * (1 - p))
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
                    scaleX = 1 - Goutte.FALL_NARROW * fall,
                    scaleY = 1 + Goutte.FALL_STRETCH * fall,
                )
            }

            fall >= 1f -> {
                val squash = sin(impact * PI.toFloat()) * (1 - impact) * Goutte.SQUASH
                drop(dot, anchors.dotSize, alpha = choreography.dropAlpha(u), scaleX = 1 + squash, scaleY = 1 - squash)
                if (impact > 0f && impact < 1f) {
                    ring(
                        dot.copy(y = dot.y + anchors.dotSize * Goutte.SPLASH_DROP),
                        lerp(anchors.dotSize * Goutte.SPLASH_FROM, anchors.dotSize * Goutte.SPLASH_TO, Easings.slowEffects(impact)),
                        Goutte.SPLASH_ALPHA * (1 - impact),
                        flatten = Goutte.SPLASH_FLATTEN,
                    )
                    glint(dot, anchors.dotSize * Goutte.GLINT_REACH, Goutte.GLINT_ALPHA * (1 - impact))
                }
            }
        }
        if (time.holdMillis != null) sonar(anchors, time.holdMillis)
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
            lerp(anchors.slotDiameter / 2, anchors.slotDiameter * Goutte.SONAR_REACH, Easings.slowEffects(p)),
            Goutte.SONAR_ALPHA * (1 - p),
        )
    }

    /** Le halo, construit une fois par taille d'écran : chaque image ne fait que varier son opacité. */
    private val glowBrush =
        Brush.radialGradient(
            colors = listOf(BrandColorTokens.water.copy(alpha = Goutte.GLOW_ALPHA), BrandColorTokens.water.copy(alpha = 0f)),
            center = Offset(center.x, center.y * Goutte.GLOW_HEIGHT),
            radius = diagonal * Goutte.GLOW_REACH,
        )

    private fun DrawScope.background(glow: Float) {
        drawRect(BrandColorTokens.deepWater)
        if (glow > 0f) drawRect(glowBrush, alpha = glow.coerceIn(0f, 1f))
    }

    private fun DrawScope.bubbles(
        timeMillis: Long,
        strength: Float,
    ) {
        if (strength <= Goutte.MIN_STRENGTH) return
        val t = timeMillis.toFloat()
        bubbles.forEach { b ->
            val travel = t * b.speed * b.depth * density
            val y = ((b.y - travel) % size.height + size.height) % size.height
            val x = b.x + sin(t / Goutte.BUBBLE_SWAY_MS.toFloat() + b.phase) * unit * Goutte.BUBBLE_SWAY * b.depth
            val r = b.radius * b.depth
            val alpha = strength * Goutte.BUBBLE_ALPHA * b.depth
            drawCircle(BrandColorTokens.foam.copy(alpha = alpha), r, Offset(x, y), style = bubbleStroke)
            drawCircle(
                BrandColorTokens.foam.copy(alpha = alpha * Goutte.BUBBLE_SHINE),
                r * Goutte.BUBBLE_SHINE_SIZE,
                Offset(x - r * Goutte.BUBBLE_SHINE_SHIFT, y - r * Goutte.BUBBLE_SHINE_SHIFT),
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
            style = ringStroke,
        )
        val inner = radius * Goutte.RING_INNER
        drawOval(
            BrandColorTokens.foam.copy(alpha = a * Goutte.RING_INNER_ALPHA),
            Offset(at.x - inner, at.y - inner * flatten),
            Size(inner * 2, inner * 2 * flatten),
            style = ringInnerStroke,
        )
    }

    private fun DrawScope.glint(
        at: Offset,
        radius: Float,
        alpha: Float,
    ) {
        if (alpha <= 0f || radius <= 0f) return
        translate(at.x, at.y) {
            scale(radius, radius, pivot = Offset.Zero) {
                drawCircle(glintBrush, 1f, Offset.Zero, alpha = alpha.coerceIn(0f, 1f), blendMode = BlendMode.Plus)
            }
        }
    }

    /** Le monogramme (identite/icones/b-monogramme.svg) : disque de marque, P creux, queue d'or. */
    private fun DrawScope.mark(
        at: Offset,
        diameter: Float,
    ) {
        if (diameter <= 0f) return
        drawCircle(BrandColorTokens.mark, diameter / 2, at)
        val s = diameter / ICON_CIRCLE * Goutte.MONOGRAM_SCALE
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
        translate(at.x, at.y) {
            scale(scaleX * side, scaleY * side, pivot = Offset.Zero) {
                rotate(Goutte.DROP_ROTATION, pivot = Offset.Zero) {
                    drawPath(dropPath, BrandColorTokens.gold, alpha = alpha.coerceIn(0f, 1f))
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

        const val MILLIS = 1000f
        const val HALF = 0.5f

        /** Les bulles, semées une fois par taille d'écran : leur nombre suit la surface. */
        private fun seedBubbles(
            size: Size,
            iconPx: Float,
            unit: Float,
        ): List<Bubble> {
            val count = (size.width * size.height / (iconPx * iconPx * Goutte.BUBBLE_DENSITY)).roundToInt()
            return List(count) { i ->
                Bubble(
                    x = random(i) * size.width,
                    y = random(i + 99) * size.height,
                    radius = unit * (1 + random(i + 7) * Goutte.BUBBLE_RADIUS_RANGE),
                    speed = Goutte.BUBBLE_SPEED_MIN + random(i + 3) * Goutte.BUBBLE_SPEED_RANGE,
                    phase = random(i + 5) * GoutteChoreography.TAU,
                    depth = Goutte.BUBBLE_DEPTH_MIN + random(i + 11) * (1 - Goutte.BUBBLE_DEPTH_MIN),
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
