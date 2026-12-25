package tech.foyang.pisca.core.charts

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.charts.growth.ForecastPoint
import tech.foyang.pisca.core.charts.growth.GrowthChart
import tech.foyang.pisca.core.charts.growth.GrowthChartState
import tech.foyang.pisca.core.charts.growth.GrowthSeries
import tech.foyang.pisca.core.charts.growth.WeighingPoint
import tech.foyang.pisca.core.charts.growth.daySpacing
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.model.Estimate
import kotlin.test.Test
import kotlin.test.assertEquals

/** ENF-5.7 : TalkBack lit le résumé à la place du tracé, et « Voir en tableau » donne chaque ligne d'un trait. */
@OptIn(ExperimentalTestApi::class)
class GrowthChartSemanticsTest {
    private val series =
        GrowthSeries(
            forecast =
                listOf(
                    ForecastPoint(0, Estimate(5, 5, 5)),
                    ForecastPoint(14, Estimate(18, 16, 20)),
                    ForecastPoint(28, Estimate(45, 41, 50)),
                ),
            weighings = listOf(WeighingPoint(14, 17), WeighingPoint(28, 1_240, toCheck = true)),
            gapPercent = -8,
        )

    @Test
    fun theSummaryReplacesThePlot() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme(reducedMotion = true) { GrowthChart(GrowthChartState.Shown(series)) } }
            onNodeWithContentDescription(
                "Ton lot grossit 8\u00A0% moins vite que prévu. Pesée la plus basse : 17 grammes, jour 14. " +
                    "La plus haute : 1,24 kilogramme, jour 28. La dernière : 1,24 kilogramme, jour 28. " +
                    "Une pesée est à vérifier.",
            ).assertIsDisplayed()
        }

    @Test
    fun theTableReadsEachRowInOneGo() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme(reducedMotion = true) { GrowthChart(GrowthChartState.Shown(series)) } }
            onNodeWithText("Voir en tableau").performClick()
            onNodeWithContentDescription("jour 14, prévu environ 18 grammes, entre 16 grammes et 20 grammes, pesé 17 grammes")
                .assertIsDisplayed()
            onNodeWithContentDescription(
                "jour 28, prévu environ 45 grammes, entre 41 grammes et 50 grammes, pesé 1,24 kilogramme, pesée à vérifier",
            ).assertIsDisplayed()
        }

    @Test
    fun dayLabelsFallOnWholeWeeks() {
        assertEquals(49, daySpacing(238, 5))
        assertEquals(35, daySpacing(98, 3))
        assertEquals(3, daySpacing(14, 5))
    }
}
