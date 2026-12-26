package tech.foyang.pisca.core.charts.growth

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.axis.Axis
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisGuidelineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLineComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.decoration.Decoration
import com.patrykandpatrick.vico.compose.cartesian.decoration.HorizontalLine
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.DefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.LineCartesianLayerMarkerTarget
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.Insets
import com.patrykandpatrick.vico.compose.common.component.ShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.charts.chartLabelStyle
import tech.foyang.pisca.core.charts.resources.Res
import tech.foyang.pisca.core.charts.resources.growth_beyond_table
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.GrowthChart
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke
import tech.foyang.pisca.core.ui.format.CycleDayFormatter
import tech.foyang.pisca.core.ui.format.WeightFormatter
import tech.foyang.pisca.core.ui.weight.cycleDaySymbol
import tech.foyang.pisca.core.ui.weight.rememberWeightNotation
import kotlin.math.ceil
import kotlin.math.roundToLong

/**
 * Le tracé Vico de la courbe : la bande de fourchette, la courbe prévue, les pesées en points (anneau pour une pesée
 * à vérifier), la limite de la table. Tout tient dans la largeur : ni défilement ni zoom.
 */
@Composable
internal fun GrowthPlot(
    series: GrowthSeries,
    modifier: Modifier = Modifier,
) {
    val large = LocalDensity.current.fontScale >= GrowthChart.SPARSE_LABELS_FROM_SCALE
    val labels = if (large) GrowthChart.AXIS_LABELS_LARGE else GrowthChart.AXIS_LABELS
    val scale = remember(series, labels) { GrowthScale.of(series, labels) }
    val days = (series.forecast.map { it.day } + series.weighings.map { it.day })
    val firstDay = days.minOrNull() ?: 0
    val lastDay = days.maxOrNull() ?: 0
    val daySpacing = daySpacing(lastDay - firstDay, labels)
    val layer = rememberGrowthLayer(series, scale)
    val chart =
        rememberCartesianChart(
            layer,
            startAxis = rememberWeightAxis(scale),
            bottomAxis = rememberDayAxis(daySpacing),
            marker = rememberWeightMarker(),
            decorations = rememberGrowthDecorations(series),
            getXStep = { _, _, _ -> 1.0 },
        )
    val model = remember(series) { growthModel(series) }
    CartesianChartHost(
        chart = chart,
        model = model,
        modifier = modifier.clipToBounds().progressiveReveal(),
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        zoomState = rememberVicoZoomState(zoomEnabled = false, initialZoom = Zoom.Content),
    )
}

/** La courbe prévue en série 0 si elle existe, puis les pesées : chaque série a sa ligne, dans le même ordre. */
private fun growthModel(series: GrowthSeries): CartesianChartModel =
    CartesianChartModel(
        LineCartesianLayerModel.build {
            if (series.forecast.isNotEmpty()) series(series.forecast.map { it.day }, series.forecast.map { it.grams.value })
            if (series.weighings.isNotEmpty()) series(series.weighings.map { it.day }, series.weighings.map { it.grams })
        },
    )

@Composable
private fun rememberGrowthLayer(
    series: GrowthSeries,
    scale: GrowthScale,
): LineCartesianLayer {
    val domain = PiscaTheme.domain
    val forecastLine =
        LineCartesianLayer.rememberLine(
            fill = remember(domain) { LineCartesianLayer.LineFill.single(Fill(domain.water.color)) },
            stroke = LineCartesianLayer.LineStroke.Continuous(thickness = PiscaStroke.emphasis, cap = StrokeCap.Round),
        )
    val weighingLine =
        LineCartesianLayer.rememberLine(
            fill = remember { LineCartesianLayer.LineFill.single(Fill.Transparent) },
            stroke = LineCartesianLayer.LineStroke.Continuous(thickness = PiscaSpacing.space0),
            pointProvider = rememberWeighingPoints(series),
        )
    val lines =
        buildList {
            if (series.forecast.isNotEmpty()) add(forecastLine)
            if (series.weighings.isNotEmpty()) add(weighingLine)
        }.ifEmpty { listOf(forecastLine) }
    return rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(lines),
        // Jamais nul : sans pesée, aucun point ne donne de largeur, et le zoom « tout le contenu » diviserait par zéro.
        pointSpacing = GrowthChart.point,
        rangeProvider = remember(scale) { CartesianLayerRangeProvider.fixed(minY = 0.0, maxY = scale.top) },
    )
}

/** Une pesée : un point plein. Une pesée à vérifier : un anneau plus grand, en couleur d'attention (forme et couleur). */
@Composable
private fun rememberWeighingPoints(series: GrowthSeries): LineCartesianLayer.PointProvider {
    val scheme = MaterialTheme.colorScheme
    val attention = PiscaTheme.domain.attention.color
    val dot = rememberShapeComponent(fill = Fill(scheme.onSurface), shape = CircleShape)
    val ring =
        rememberShapeComponent(
            fill = Fill(scheme.surface),
            shape = CircleShape,
            strokeFill = Fill(attention),
            strokeThickness = GrowthChart.flaggedRing,
        )
    val toCheck = remember(series) { series.flaggedWeighings() }
    return remember(dot, ring, toCheck) { WeighingPoints(dot, ring, toCheck) }
}

/**
 * Les pesées à vérifier, repérées par leur jour et leur poids : la pesée, pas le jour, porte l'anneau. Deux pesées
 * du même jour ne le prennent pas toutes les deux parce que l'une est signalée.
 */
internal fun GrowthSeries.flaggedWeighings(): Set<Pair<Double, Double>> =
    weighings
        .filter { it.toCheck }
        .map { it.day.toDouble() to it.grams.toDouble() }
        .toSet()

private class WeighingPoints(
    dot: ShapeComponent,
    ring: ShapeComponent,
    private val toCheck: Set<Pair<Double, Double>>,
) : LineCartesianLayer.PointProvider {
    private val plain = LineCartesianLayer.Point(dot, GrowthChart.point)
    private val flagged = LineCartesianLayer.Point(ring, GrowthChart.flaggedPoint)

    override fun getPoint(
        entry: LineCartesianLayerModel.Entry,
        extraStore: ExtraStore,
    ): LineCartesianLayer.Point = if (entry.x to entry.y in toCheck) flagged else plain

    override fun getLargestPoint(extraStore: ExtraStore): LineCartesianLayer.Point = flagged
}

@Composable
private fun rememberWeightAxis(scale: GrowthScale): VerticalAxis<Axis.Position.Vertical.Start> {
    val notation = rememberWeightNotation()
    val scheme = MaterialTheme.colorScheme
    return VerticalAxis.rememberStart(
        line = rememberAxisLineComponent(fill = Fill(scheme.outline), thickness = GrowthChart.guide),
        label = rememberAxisLabelComponent(style = chartLabelStyle(), lineCount = 1, overflow = TextOverflow.Visible),
        valueFormatter =
            remember(notation) {
                CartesianValueFormatter {
                    _,
                    value,
                    _,
                    ->
                    WeightFormatter.format(value.roundToLong(), notation)
                }
            },
        tick = null,
        guideline = rememberAxisGuidelineComponent(fill = Fill(scheme.outlineVariant), thickness = GrowthChart.guide),
        itemPlacer = remember(scale) { VerticalAxis.ItemPlacer.step(step = { scale.step }) },
    )
}

@Composable
private fun rememberDayAxis(spacing: Int): HorizontalAxis<Axis.Position.Horizontal.Bottom> {
    val symbol = cycleDaySymbol()
    val scheme = MaterialTheme.colorScheme
    return HorizontalAxis.rememberBottom(
        line = rememberAxisLineComponent(fill = Fill(scheme.outline), thickness = GrowthChart.guide),
        label = rememberAxisLabelComponent(style = chartLabelStyle(), lineCount = 1, overflow = TextOverflow.Visible),
        valueFormatter = remember(symbol) { CartesianValueFormatter { _, value, _ -> CycleDayFormatter.short(value.toInt(), symbol) } },
        tick = null,
        guideline = null,
        itemPlacer = remember(spacing) { HorizontalAxis.ItemPlacer.aligned(spacing = { spacing }, addExtremeLabelPadding = true) },
    )
}

/** Au toucher, le repère dit le poids exact du point, écrit par le formateur de core:ui. */
@Composable
private fun rememberWeightMarker(): DefaultCartesianMarker {
    val notation = rememberWeightNotation()
    val scheme = MaterialTheme.colorScheme
    val label =
        rememberTextComponent(
            style = chartLabelStyle().copy(color = scheme.onSurface),
            padding = Insets(PiscaSpacing.space2, PiscaSpacing.space1, PiscaSpacing.space2, PiscaSpacing.space1),
            background = rememberShapeComponent(fill = Fill(scheme.surfaceContainerHighest), shape = MaterialTheme.shapes.small),
        )
    return rememberDefaultCartesianMarker(
        label = label,
        valueFormatter =
            remember(notation) {
                DefaultCartesianMarker.ValueFormatter { _, targets ->
                    targets
                        .filterIsInstance<LineCartesianLayerMarkerTarget>()
                        .flatMap { it.points }
                        .joinToString(" · ") { WeightFormatter.format(it.entry.y.roundToLong(), notation) }
                }
            },
        guideline = rememberLineComponent(fill = Fill(scheme.outline), thickness = GrowthChart.guide),
    )
}

/** La bande sous les courbes ; la limite de la table, si la courbe la dépasse, marquée et nommée. */
@Composable
private fun rememberGrowthDecorations(series: GrowthSeries): List<Decoration> {
    val band =
        PiscaTheme.domain.water.band
            .copy(alpha = GrowthChart.BAND_OPACITY)
    val limit = series.beyondTableLimit()
    val beyond = stringResource(Res.string.growth_beyond_table)
    val scheme = MaterialTheme.colorScheme
    val limitLine = rememberLineComponent(fill = Fill(scheme.onSurfaceVariant), thickness = GrowthChart.guide)
    val limitLabel =
        rememberTextComponent(
            style = chartLabelStyle(),
            margins = Insets(PiscaSpacing.space1, PiscaSpacing.space1, PiscaSpacing.space1, PiscaSpacing.space1),
        )
    return remember(series, band, limit, beyond, limitLine, limitLabel) {
        listOfNotNull(
            ForecastBand(series.forecast, band),
            limit?.let { grams ->
                HorizontalLine(y = { grams.toDouble() }, line = limitLine, labelComponent = limitLabel, label = { beyond })
            },
        )
    }
}

/** Apparition par tracé progressif, de gauche à droite (de droite à gauche en RTL) ; immédiate si le mouvement est réduit. */
@Composable
private fun Modifier.progressiveReveal(): Modifier {
    val motion = PiscaTheme.motion
    val progress = remember { Animatable(if (motion.reduced) 1f else 0f) }
    LaunchedEffect(motion.reduced) {
        if (motion.reduced) progress.snapTo(1f) else progress.animateTo(1f, motion.defaultEffects())
    }
    return drawWithContent {
        val shown = size.width * progress.value
        if (layoutDirection == LayoutDirection.Rtl) {
            clipRect(left = size.width - shown) { this@drawWithContent.drawContent() }
        } else {
            clipRect(right = shown) { this@drawWithContent.drawContent() }
        }
    }
}

/** L'écart entre deux étiquettes de jour : en semaines entières dès qu'il dépasse une semaine, l'unité du pisciculteur. */
internal fun daySpacing(
    span: Int,
    labels: Int,
): Int {
    val raw = ceil(span.coerceAtLeast(1).toDouble() / labels).toInt().coerceAtLeast(1)
    return if (raw <= DAYS_PER_WEEK) raw else ceil(raw.toDouble() / DAYS_PER_WEEK).toInt() * DAYS_PER_WEEK
}

private const val DAYS_PER_WEEK = 7
