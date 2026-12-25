package tech.foyang.pisca.core.charts.growth

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.decoration.Decoration

/**
 * La bande de fourchette de la courbe prévue (`water.band`, composants.md §13) : l'aire entre les bornes basse et
 * haute de chaque point prévu, sous les courbes. Vico ne remplit pas entre deux séries ; la bande se place avec les
 * mêmes repères que ses couches (bord de départ, marge, pas en x, échelle en y).
 */
internal class ForecastBand(
    private val forecast: List<ForecastPoint>,
    private val color: Color,
) : Decoration {
    private val paint = Paint()

    override fun drawUnderLayers(context: CartesianDrawingContext) {
        if (forecast.size < 2) return
        with(context) {
            val yRange = ranges.getYRange(null)
            val start = if (isLtr) layerBounds.left else layerBounds.right
            val origin = start + layoutDirectionMultiplier * layerDimensions.startPadding - scroll

            fun x(day: Int): Float =
                origin + layoutDirectionMultiplier * layerDimensions.xSpacing * ((day - ranges.minX) / ranges.xStep).toFloat()

            fun y(grams: Long): Float = layerBounds.bottom - ((grams - yRange.minY) / yRange.length).toFloat() * layerBounds.height
            val path = Path()
            forecast.forEachIndexed { index, point ->
                if (index == 0) path.moveTo(x(point.day), y(point.grams.high)) else path.lineTo(x(point.day), y(point.grams.high))
            }
            forecast.asReversed().forEach { point -> path.lineTo(x(point.day), y(point.grams.low)) }
            path.close()
            paint.color = color
            canvas.save()
            canvas.clipRect(layerBounds)
            canvas.drawPath(path, paint)
            canvas.restore()
        }
    }
}
