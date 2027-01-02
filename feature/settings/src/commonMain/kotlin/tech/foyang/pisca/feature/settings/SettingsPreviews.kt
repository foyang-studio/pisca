package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun SettingsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { SettingsContent(previewState, {}, {}, onSearch = {}, onHelp = {}) }
}

/** Une ferme à un seul bac : il se dessine en grand. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun SettingsOneTankPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val farm = FarmGlance(name = null, previewFarm.tanks.take(1))
    ScreenPreviewFrame(mode) { SettingsContent(FarmGlanceState(farm, answered = true), {}, {}, onSearch = {}, onHelp = {}) }
}

private val farmId = FarmId.new()

private fun tank(
    name: String,
    type: TankType,
    shape: TankShape,
    liters: Long,
    day: Int? = null,
): TankOverview {
    val tank = Tank(TankId.new(), farmId, name, type, shape, liters, FeedingMode.Satiety)
    val today = LocalDate.parse("2026-12-29")
    val batch = day?.let { Batch(BatchId.new(), farmId, BatchDraft(tank.id, today.minus(it, DateTimeUnit.DAY))) }
    return TankOverview(tank, batch?.let { CurrentBatch(it, today, day, emptyMap(), stock = null) })
}

internal val previewState: FarmGlanceState get() = FarmGlanceState(previewFarm, answered = true)

internal val previewFarm: FarmGlance =
    FarmGlance(
        "Ferme Mbouda",
        listOf(
            tank("Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000, day = 12),
            tank("Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500, day = 84),
            tank("Bac 3", TankType.Concrete, TankShape.Round(300, 100), 7_068),
        ),
    )
