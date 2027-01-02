package tech.foyang.pisca.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.feature.bacs.TanksContent
import tech.foyang.pisca.feature.bacs.TanksUiState
import tech.foyang.pisca.feature.settings.SettingsScreen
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
                            val state = TodayUiState(loaded = true, farmName = "Ferme Mbouda", tanks = tanks)
                            TodayContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar)
                        }

                        Destination.Tanks -> {
                            val state = TanksUiState.Ready(tanks.map { TankOverview(it, current = null) })
                            TanksContent(state, onSearch = {}, onHelp = {}, contentPadding = underBar)
                        }

                        Destination.Farm -> {
                            SettingsScreen(onOpen = {}, onSearch = {}, onHelp = {}, contentPadding = underBar)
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
