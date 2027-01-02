package tech.foyang.pisca.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import kotlin.test.Test

/** R9 : chaque écran de la feature, en clair, en sombre et avec le texte à 200 % (ENF-5). */
@OptIn(ExperimentalTestApi::class)
class ScreenScreenshotTest {
    @Test
    fun today() = captureAll("today", TODAY) { TodayPreview(it) }

    /** Le repas de 7 h est donné, celui de 11 h pas encore noté, celui de 15 h à donner, celui de 19 h à venir. */
    private val afternoon =
        RealFarm().fedYesterday().at(7, 5).run {
            runBlocking { gestures.feed(day().line(key(1))!!.tank.plan, day().line(key(1))!!.meal) }
            at(15, 10)
        }

    private fun state(
        farm: RealFarm,
        entry: DayEntry = DayEntry(),
    ) = farm.day().let { TodayUiState(loaded = true, farm.farm.name, farm.tanks, it.stockedTanks, day = it, entry = entry) }

    @Test
    fun meals() = captureAll("today_meals", 1500, largest = 2900) { TodayMealsPreview(it, state(afternoon)) }

    /** Sur une tablette, la journée à gauche et les bacs à droite. */
    @Test
    fun tablet() {
        for ((name, size) in mapOf("landscape" to (1280 to 800), "portrait" to (800 to 1280))) {
            for (mode in listOf(ScreenPreviewMode.Light, ScreenPreviewMode.Dark)) {
                capture("today_meals_${name}_${mode.name.lowercase()}", size.second, width = size.first) {
                    TodayMealsPreview(mode, state(afternoon))
                }
            }
        }
    }

    /** Un repas vient d'être noté, l'animal avait refusé celui d'avant : l'alerte en haut, l'annonce en bas. */
    @Test
    fun noted() {
        val farm = RealFarm().fedYesterday().at(7, 5)
        val state =
            runBlocking {
                val first = checkNotNull(farm.day().line(farm.key(1)))
                val fed = farm.gestures.feed(first.tank.plan, first.meal)
                farm.gestures.note(
                    farm
                        .day()
                        .line(farm.key(1))!!
                        .tank.plan,
                    farm.day().line(farm.key(1))!!.meal,
                    Appetite.Refused,
                )
                val quantity = FeedQuantity.Units(11, farm.box.id.value)
                state(farm, DayEntry(notice = DayNotice.Fed(farm.key(1), "Bac 1", quantity, farm.batch, fed)))
            }
        captureAll("today_noted", 1100, largest = 1700) { TodayMealsPreview(it, state) }
    }

    /** Ni nombre ni poids de boîte : aucun chiffre inventé. */
    @Test
    fun unknown() {
        val state = state(RealFarm(weighedBox = false, stockedCount = null).at(7, 5))
        captureAll("today_unknown", 1400, largest = 2400) { TodayMealsPreview(it, state) }
    }

    @Test
    fun unreadable() = captureAll("today_unreadable", TODAY) { TodayUnreadablePreview(it) }

    /** Le détail s'ouvre dans sa propre fenêtre : elle se photographie seule. */
    @Test
    fun details() {
        for ((name, rank) in listOf("otherwise" to 2, "given" to 1)) {
            captureAll(
                "today_$name",
                TODAY,
                window = isDialog(),
            ) { TodayMealsPreview(it, state(afternoon, DayEntry(opened = afternoon.key(rank)))) }
        }
    }

    /** L'eau suit la palette (V5a) : la palette par défaut est déjà dans [today]. */
    @Test
    fun todayPalettes() =
        (PiscaPalette.entries - PiscaPalette.Default).forEach { palette ->
            val name = palette.name.lowercase()
            capture("today_${name}_light", TODAY) { TodayLightPalettePreview(palette) }
            capture("today_${name}_dark", TODAY) { TodayDarkPalettePreview(palette) }
        }

    private fun captureAll(
        name: String,
        height: Int,
        largest: Int = height,
        window: SemanticsMatcher = isRoot(),
        content: @Composable (ScreenPreviewMode) -> Unit,
    ) = ScreenPreviewMode.entries.forEach { mode ->
        capture("${name}_${mode.name.lowercase()}", if (mode == ScreenPreviewMode.Largest) largest else height, window) { content(mode) }
    }

    private fun capture(
        name: String,
        height: Int,
        window: SemanticsMatcher = isRoot(),
        width: Int = WIDTH,
        content: @Composable () -> Unit,
    ) = runDesktopComposeUiTest(width = width, height = height) {
        setContent(content)
        onNode(window).captureRoboImage("src/jvmTest/snapshots/screens/$name.png")
    }

    private companion object {
        const val WIDTH = 360
        const val TODAY = 780
    }
}
