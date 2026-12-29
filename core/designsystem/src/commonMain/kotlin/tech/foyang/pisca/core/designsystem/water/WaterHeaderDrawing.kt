package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.color.PiscaWaterColors
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Vivier
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.WaterHeader
import kotlin.math.PI
import kotlin.math.cos

/**
 * Le dessin de l'en-tête d'eau, gardé tant que sa taille et ses couleurs ne changent pas.
 *
 * @param area toute l'eau, y compris derrière l'heure et la batterie. Elle est plus haute que la place où l'on dessine : ne
 *   jamais lire la taille du `DrawScope` ici.
 */
internal class WaterHeaderDrawing(
    colors: PiscaWaterColors,
    light: Color,
    private val silure: SideSilure,
    private val silures: Boolean,
    private val area: Size,
    density: Density,
) {
    private val wave = with(density) { WaterHeader.wave.toPx() }
    private val rayWidth = with(density) { WaterHeader.rayWidth.toPx() }
    private val look =
        SideSilure.Look(
            length = minOf(with(density) { WaterHeader.fish.toPx() }, area.width * WaterHeader.FISH_SHARE),
            color = colors.headerFish,
            eye = colors.headerBottom,
            alpha = WaterHeader.FISH_OPACITY,
        )
    private val waveLength = area.width / WaterHeader.WAVES
    private val body = bodyPath()
    private val gradient = Brush.verticalGradient(listOf(colors.headerTop, colors.headerBottom), endY = area.height)
    private val deep = Rect(0f, 0f, area.width, area.height - wave)

    /** Les rais s'éteignent avant la vague : ils n'y laissent aucun trait. */
    private val ray = Brush.verticalGradient(listOf(light, light.copy(alpha = 0f)), endY = deep.bottom * WaterHeader.RAY_REACH)

    fun DrawScope.draw(turn: Float) {
        clipRect(right = area.width, bottom = area.height) {
            // La vague avance d'un nombre entier de longueurs d'onde par tour.
            withTransform({ translate(-waveLength * ((turn * Vivier.WAVE_TURNS) % 1f)) }) { drawPath(body, gradient) }
        }
        clipRect(bottom = deep.bottom - wave) {
            for (i in 0 until WaterHeader.RAYS) {
                val pulse = (1 + cos(2 * PI.toFloat() * (turn * Vivier.RAY_BEATS + i.toFloat() / WaterHeader.RAYS))) / 2
                val alpha = WaterHeader.RAY_OPACITY * (WaterHeader.RAY_DIMMEST + (1 - WaterHeader.RAY_DIMMEST) * pulse)
                val x = area.width * (i + 0.5f) / WaterHeader.RAYS
                withTransform({ rotate(WaterHeader.RAY_TILT, Offset(x, 0f)) }) {
                    drawRect(ray, Offset(x - rayWidth / 2, -rayWidth), Size(rayWidth, area.height + rayWidth), alpha)
                }
            }
            if (silures) {
                for (place in SideSilure.Place.entries) {
                    with(silure) {
                        swim(place, turn, deep, look)
                    }
                }
            }
        }
    }

    /** L'eau et sa vague, plus large d'une longueur d'onde que l'en-tête pour pouvoir avancer. */
    private fun bodyPath(): Path =
        Path().apply {
            val base = area.height - wave / 2
            moveTo(0f, 0f)
            lineTo(0f, base)
            for (i in 0..WaterHeader.WAVES) {
                val x = i * waveLength
                quadraticTo(x + waveLength / 4, base - wave, x + waveLength / 2, base)
                quadraticTo(x + waveLength * 3 / 4, base + wave, x + waveLength, base)
            }
            lineTo(area.width + waveLength, 0f)
            close()
        }
}
