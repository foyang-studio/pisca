package tech.foyang.pisca.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.feature.bacs.TanksContent
import tech.foyang.pisca.feature.bacs.TanksUiState
import tech.foyang.pisca.feature.settings.FarmGlance
import tech.foyang.pisca.feature.settings.FarmGlanceState
import tech.foyang.pisca.feature.settings.SettingsContent
import tech.foyang.pisca.feature.today.TodayContent
import tech.foyang.pisca.feature.today.TodayUiState
import kotlin.test.Test

/** Chaque destination telle qu'on la voit : l'écran entier et la barre posée dessus. */
@OptIn(ExperimentalTestApi::class)
class WholeScreenScreenshotTest {
    private val farm = FarmId.new()
    private val tanks =
        listOf(
            tank("Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000),
            tank("Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500),
        )

    /** Le premier bac a un lot, le second attend le sien. */
    private val batch =
        CurrentBatch(
            batch = Batch(BatchId.new(), farm, BatchDraft(tanks.first().id, LocalDate(2026, 12, 17), stockedCount = 240)),
            today = LocalDate(2026, 12, 29),
            day = 12,
            speciesNames = emptyMap(),
            stock = StockReading.Known(StockEstimate(Estimate(235, 230, 241), EstimateBasis.Count, daysSinceCount = 3)),
        )

    @Test
    fun wholeScreens() {
        for (destination in Destination.entries) {
            for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) capture(destination, mode)
        }
        capture(Destination.Tanks, ScreenPreviewMode.Light, PiscaPalette.Argile)
    }

    private fun capture(
        destination: Destination,
        mode: ScreenPreviewMode,
        palette: PiscaPalette = PiscaPalette.Default,
    ) = runDesktopComposeUiTest(width = 360, height = 780) {
        val stack = RouteStack(mapOf(Destination.Today to listOf(Route.Today)), destination)
        setContent {
            ScreenPreviewFrame(mode, palette) {
                WithDestinationBar(stack, typing = false) { underBar ->
                    when (destination) {
                        Destination.Today -> {
                            val state = TodayUiState(loaded = true, "Ferme Mbouda", tanks, stocked = setOf(tanks.first().id))
                            TodayContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar)
                        }

                        Destination.Tanks -> {
                            val state = TanksUiState.Ready(listOf(TankOverview(tanks[0], batch), TankOverview(tanks[1], current = null)))
                            TanksContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar)
                        }

                        Destination.Farm -> {
                            val overviews = listOf(TankOverview(tanks[0], batch), TankOverview(tanks[1], current = null))
                            val glance = FarmGlanceState(FarmGlance("Ferme Mbouda", overviews), answered = true)
                            SettingsContent(glance, {}, {}, onSearch = {}, onHelp = {}, contentPadding = underBar)
                        }
                    }
                }
            }
        }
        val name = listOfNotNull(destination.name, mode.name, palette.name.takeIf { palette != PiscaPalette.Default })
        onRoot().captureRoboImage("src/jvmTest/snapshots/screens/app_${name.joinToString("_").lowercase()}.png")
    }

    private fun tank(
        name: String,
        type: TankType,
        shape: TankShape,
        liters: Long,
    ) = Tank(TankId.new(), farm, name, type, shape, liters, FeedingMode.Satiety)
}
