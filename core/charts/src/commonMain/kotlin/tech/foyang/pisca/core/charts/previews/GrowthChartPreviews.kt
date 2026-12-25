package tech.foyang.pisca.core.charts.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.charts.growth.ForecastPoint
import tech.foyang.pisca.core.charts.growth.GrowthChart
import tech.foyang.pisca.core.charts.growth.GrowthChartState
import tech.foyang.pisca.core.charts.growth.GrowthSeries
import tech.foyang.pisca.core.charts.growth.WeighingPoint
import tech.foyang.pisca.core.model.Estimate

/** Une courbe prévue de tilapia, de l'alevin à 400 g, avec une fourchette d'environ 10 % (valeurs d'exemple). */
private val forecast =
    listOf(
        ForecastPoint(0, Estimate(5, 5, 5)),
        ForecastPoint(14, Estimate(18, 16, 20)),
        ForecastPoint(28, Estimate(45, 41, 50)),
        ForecastPoint(42, Estimate(90, 81, 99)),
        ForecastPoint(56, Estimate(150, 135, 165)),
        ForecastPoint(70, Estimate(225, 203, 248)),
        ForecastPoint(84, Estimate(310, 279, 341)),
        ForecastPoint(98, Estimate(400, 360, 440)),
    )

/** Au début du cycle, la courbe prévue ne va pas plus loin que la sixième semaine. */
private const val SINGLE_HORIZON = 42

private val weighings = listOf(WeighingPoint(14, 17), WeighingPoint(28, 41), WeighingPoint(42, 83))

/** Un cycle long qui sort de la table à 2 kg, avec une pesée incohérente à vérifier. */
private val longForecast =
    forecast +
        listOf(
            ForecastPoint(126, Estimate(620, 558, 682)),
            ForecastPoint(154, Estimate(900, 810, 990)),
            ForecastPoint(182, Estimate(1_300, 1_170, 1_430)),
            ForecastPoint(210, Estimate(1_850, 1_665, 2_035)),
            ForecastPoint(238, Estimate(2_300, 2_070, 2_530)),
        )

private val longWeighings =
    listOf(
        WeighingPoint(28, 44),
        WeighingPoint(70, 230),
        WeighingPoint(126, 640),
        WeighingPoint(133, 1_950, toCheck = true),
        WeighingPoint(182, 1_340),
    )

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartPreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) {
        GrowthChart(GrowthChartState.Shown(GrowthSeries(forecast, weighings, gapPercent = -8)))
    }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartTablePreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) {
        GrowthChart(GrowthChartState.Shown(GrowthSeries(forecast, weighings, gapPercent = -8)), initiallyAsTable = true)
    }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartSinglePreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) {
        GrowthChart(GrowthChartState.Shown(GrowthSeries(forecast.filter { it.day <= SINGLE_HORIZON }, weighings.take(1), gapPercent = -6)))
    }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartForecastOnlyPreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) {
        GrowthChart(GrowthChartState.Shown(GrowthSeries(forecast, emptyList())))
    }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartBeyondTablePreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) {
        GrowthChart(GrowthChartState.Shown(GrowthSeries(longForecast, longWeighings, gapPercent = 3, tableLimitGrams = 2_000)))
    }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartEmptyPreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) { GrowthChart(GrowthChartState.Empty) }
}

@Preview(widthDp = 400)
@Composable
internal fun GrowthChartFailedPreview(
    @PreviewParameter(ChartPreviewModeProvider::class) mode: ChartPreviewMode,
) {
    ChartPreviewFrame(mode) { GrowthChart(GrowthChartState.Failed, onRetry = {}) }
}
