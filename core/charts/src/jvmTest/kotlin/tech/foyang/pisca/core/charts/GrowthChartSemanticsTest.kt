package tech.foyang.pisca.core.charts

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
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
import tech.foyang.pisca.core.charts.growth.flaggedWeighings
import tech.foyang.pisca.core.charts.growth.tableLines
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

    private val sameDay =
        series.copy(weighings = listOf(WeighingPoint(14, 17), WeighingPoint(14, 19, toCheck = true), WeighingPoint(28, 44)))

    @Test
    fun twoWeighingsOnOneDayBothShowInEntryOrder() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme(reducedMotion = true) { GrowthChart(GrowthChartState.Shown(sameDay)) } }
            onNodeWithText("Voir en tableau").performClick()
            val rows = onAllNodes(hasContentDescription("jour 14, ", substring = true)).fetchSemanticsNodes()
            assertEquals(
                listOf(
                    "jour 14, prévu environ 18 grammes, entre 16 grammes et 20 grammes, pesé 17 grammes",
                    "jour 14, prévu environ 18 grammes, entre 16 grammes et 20 grammes, pesé 19 grammes, pesée à vérifier",
                ),
                rows.map { it.config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].single() },
            )
        }

    @Test
    fun tableLinesKeepEveryWeighingOfADay() {
        val lines = sameDay.tableLines()
        assertEquals(listOf(0, 14, 14, 28), lines.map { it.day })
        assertEquals(listOf(null, 17L, 19L, 44L), lines.map { it.weighing?.grams })
        assertEquals(listOf(5L, 18L, 18L, 45L), lines.map { it.forecast?.grams?.value })
        val reversed = sameDay.copy(weighings = listOf(WeighingPoint(14, 19), WeighingPoint(14, 17)))
        assertEquals(listOf(19L, 17L), reversed.tableLines().mapNotNull { it.weighing?.grams })
        assertEquals(
            listOf(null, null),
            GrowthSeries(emptyList(), listOf(WeighingPoint(3, 7), WeighingPoint(3, 8))).tableLines().map {
                it.forecast
            },
        )
    }

    @Test
    fun onlyTheFlaggedWeighingOfADayTakesTheRing() {
        assertEquals(setOf(14.0 to 19.0), sameDay.flaggedWeighings())
    }

    @Test
    fun oneWeighingTitleGivesTheWeightAndTheDayNotASpeed() =
        runDesktopComposeUiTest {
            val single = series.copy(weighings = listOf(WeighingPoint(14, 17)), gapPercent = -6)
            setContent { PiscaTheme(reducedMotion = true) { GrowthChart(GrowthChartState.Shown(single)) } }
            onNodeWithText("Première pesée : 17\u00A0g, J14").assertIsDisplayed()
            onNodeWithContentDescription("Première pesée : 17 grammes, jour 14").assertIsDisplayed()
            onNodeWithContentDescription(
                "Première pesée : 17 grammes, jour 14. Une seule pesée pour l’instant : la tendance viendra avec la suivante.",
            ).assertIsDisplayed()
        }

    @Test
    fun dayLabelsFallOnWholeWeeks() {
        assertEquals(49, daySpacing(238, 5))
        assertEquals(35, daySpacing(98, 3))
        assertEquals(3, daySpacing(14, 5))
    }
}
