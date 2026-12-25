package tech.foyang.pisca.core.charts

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.charts.previews.ChartPreviewMode
import tech.foyang.pisca.core.charts.previews.GrowthChartBeyondTablePreview
import tech.foyang.pisca.core.charts.previews.GrowthChartEmptyPreview
import tech.foyang.pisca.core.charts.previews.GrowthChartFailedPreview
import tech.foyang.pisca.core.charts.previews.GrowthChartForecastOnlyPreview
import tech.foyang.pisca.core.charts.previews.GrowthChartPreview
import tech.foyang.pisca.core.charts.previews.GrowthChartSinglePreview
import tech.foyang.pisca.core.charts.previews.GrowthChartTablePreview
import kotlin.test.Test

/**
 * R9 : chaque preview de la courbe de croissance, en clair, en sombre et à 200 % (composants.md §13). Images de
 * référence enregistrées sous Ubuntu par le workflow roborazzi-record (ci.md §2).
 */
@OptIn(ExperimentalTestApi::class)
class GrowthChartScreenshotTest {
    @Test
    fun growth() = captureAll("growth") { GrowthChartPreview(it) }

    @Test
    fun growthTable() = captureAll("growth-table", height = TALL) { GrowthChartTablePreview(it) }

    @Test
    fun growthSingle() = captureAll("growth-single") { GrowthChartSinglePreview(it) }

    @Test
    fun growthForecastOnly() = captureAll("growth-forecast-only") { GrowthChartForecastOnlyPreview(it) }

    @Test
    fun growthBeyondTable() = captureAll("growth-beyond-table") { GrowthChartBeyondTablePreview(it) }

    @Test
    fun growthEmpty() = captureAll("growth-empty") { GrowthChartEmptyPreview(it) }

    @Test
    fun growthFailed() = captureAll("growth-failed") { GrowthChartFailedPreview(it) }

    private fun captureAll(
        name: String,
        height: Int = HEIGHT,
        content: @Composable (ChartPreviewMode) -> Unit,
    ) {
        // Chaque mode est capturé, même si un autre échoue : un écart en clair ne masque pas le sombre ni le 200 %.
        val failures =
            ChartPreviewMode.entries.mapNotNull { mode ->
                runCatching {
                    runDesktopComposeUiTest(width = WIDTH, height = if (mode == ChartPreviewMode.Largest) height * 2 else height) {
                        setContent { content(mode) }
                        onRoot().captureRoboImage("src/jvmTest/snapshots/growth/$name-${mode.name.lowercase()}.png")
                    }
                }.exceptionOrNull()?.let { mode to it }
            }
        if (failures.isNotEmpty()) {
            throw AssertionError(failures.joinToString("\n") { (mode, e) -> "$name, ${mode.name} : ${e.message}" }, failures.first().second)
        }
    }

    private companion object {
        const val WIDTH = 400
        const val HEIGHT = 480
        const val TALL = 960
    }
}
