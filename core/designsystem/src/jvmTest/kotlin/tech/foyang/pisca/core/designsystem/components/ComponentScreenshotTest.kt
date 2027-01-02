package tech.foyang.pisca.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.components.previews.AdvisorCardLevelsPreview
import tech.foyang.pisca.core.designsystem.components.previews.AdvisorCardPreview
import tech.foyang.pisca.core.designsystem.components.previews.CostGaugePreview
import tech.foyang.pisca.core.designsystem.components.previews.FeedButtonPreview
import tech.foyang.pisca.core.designsystem.components.previews.FloatingBarPreview
import tech.foyang.pisca.core.designsystem.components.previews.MoneyFigurePreview
import tech.foyang.pisca.core.designsystem.components.previews.PreviewMode
import tech.foyang.pisca.core.designsystem.components.previews.QuickEntryPreview
import tech.foyang.pisca.core.designsystem.components.previews.RangeFigurePreview
import tech.foyang.pisca.core.designsystem.components.previews.TaskRowPreview
import tech.foyang.pisca.core.designsystem.components.previews.WaterChoicePreview
import kotlin.test.Test

/**
 * R9 : chaque preview de composant (composants.md §1 à §8), en clair, en sombre et à 200 %.
 * Images de référence enregistrées sous Ubuntu par le workflow roborazzi-record (ci.md §2).
 */
@OptIn(ExperimentalTestApi::class)
class ComponentScreenshotTest {
    @Test
    fun moneyFigure() = captureAll("money-figure") { MoneyFigurePreview(it) }

    @Test
    fun rangeFigure() = captureAll("range-figure") { RangeFigurePreview(it) }

    @Test
    fun feedButton() = captureAll("feed-button", height = TALL) { FeedButtonPreview(it) }

    @Test
    fun taskRow() = captureAll("task-row", height = TALL) { TaskRowPreview(it) }

    @Test
    fun advisorCard() = captureAll("advisor-card", height = TALL) { AdvisorCardPreview(it) }

    @Test
    fun advisorCardLevels() = captureAll("advisor-card-levels", height = TALL) { AdvisorCardLevelsPreview(it) }

    @Test
    fun costGauge() = captureAll("cost-gauge", height = TALL) { CostGaugePreview(it) }

    @Test
    fun quickEntry() = captureAll("quick-entry", height = TALL) { QuickEntryPreview(it) }

    @Test
    fun floatingBar() = captureAll("floating-bar") { FloatingBarPreview(it) }

    @Test
    fun waterChoice() = captureAll("water-choice", height = TWO_GROUPS) { WaterChoicePreview(it) }

    private fun captureAll(
        name: String,
        height: Int = HEIGHT,
        content: @Composable (PreviewMode) -> Unit,
    ) {
        // Chaque mode est capturé, même si un autre échoue : un écart en clair ne masque pas le sombre ni le 200 %.
        val failures =
            PreviewMode.entries.mapNotNull { mode ->
                runCatching {
                    runDesktopComposeUiTest(width = WIDTH, height = if (mode == PreviewMode.Largest) height * 2 else height) {
                        setContent { content(mode) }
                        onRoot().captureRoboImage("src/jvmTest/snapshots/components/$name-${mode.name.lowercase()}.png")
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
        const val TALL = 720
        const val TWO_GROUPS = 960
    }
}
