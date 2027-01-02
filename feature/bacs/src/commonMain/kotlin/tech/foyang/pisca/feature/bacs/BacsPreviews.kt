package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewPaletteProvider
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.stock.StockEstimate
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.domain.tank.TankSheet
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.EstimateBasis
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

private val farm = FarmId.new()
private val today = LocalDate.parse("2026-12-29")

private fun tank(
    name: String,
    type: TankType,
    shape: TankShape,
    liters: Long,
) = Tank(TankId.new(), farm, name, type, shape, liters, FeedingMode.Satiety)

private val first = tank("Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000)
private val pond = tank("Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500)
private val round = tank("Bac 3", TankType.Concrete, TankShape.Round(300, 100), 7_068)

private fun batch(
    tank: Tank,
    stock: StockReading,
) = CurrentBatch(
    batch = Batch(BatchId.new(), farm, BatchDraft(tank.id, LocalDate.parse("2026-12-17"), stockedCount = 240)),
    today = today,
    day = 12,
    speciesNames = mapOf("fr" to "Silure africain (Clarias)"),
    stock = stock,
)

/** Ce que l'app calcule des événements de [stockedSheet] : `PreviewNumbersTest` refait le calcul. */
private val declared = StockEstimate(Estimate(235, 231, 238), EstimateBasis.Declared, daysSinceCount = 3)
private val stocked = TankOverview(first, batch(first, StockReading.Known(declared)))

private val farmTanks =
    TanksUiState.Ready(listOf(stocked, TankOverview(pond, batch(pond, StockReading.Unknown(atLeast = null))), TankOverview(round, null)))

private fun event(
    entry: HusbandryEntry,
    date: String,
) = LocalDate.parse(date).let { HusbandryEvent(PiscaId.new(), entry, it.atStartOfDayIn(TimeZone.UTC), it, RecordSource.Entry, false) }

private val meal = FedMeal(today, LocalTime(7, 0), MealSlot(1, 2), FeedQuantity.Units(3, "bol"), FeedingMode.Satiety)

internal val stockedSheet: TankSheet =
    TankSheet(
        overview = stocked,
        feeding = FeedingChoices(times = listOf(LocalTime(7, 0), LocalTime(17, 30))),
        events =
            listOf(
                event(HusbandryEntry.Meal(meal), "2026-12-29"),
                event(HusbandryEntry.Deaths(2), "2026-12-28"),
                event(HusbandryEntry.StockDeclared(234L..240L), "2026-12-26"),
                event(HusbandryEntry.Weighing(WeighingSample.Together(10, 1_820)), "2026-12-22"),
            ),
        unitNames = mapOf("bol" to "bol"),
    )

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TanksPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TanksContent(farmTanks, onSearch = {}, onHelp = {}) }
}

/** Les grandes vues dans chaque palette. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TanksPalettePreview(
    @PreviewParameter(ScreenPreviewPaletteProvider::class) palette: PiscaPalette,
    mode: ScreenPreviewMode = ScreenPreviewMode.Light,
) {
    ScreenPreviewFrame(mode, palette) { TanksContent(farmTanks, onSearch = {}, onHelp = {}) }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun NoTankPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TanksContent(TanksUiState.Ready(emptyList()), onSearch = {}, onHelp = {}) }
}

@Preview(widthDp = 360, heightDp = 1300)
@Composable
internal fun TankDetailPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TankDetailContent(TankDetailUiState.Ready(stockedSheet), onBack = {}, onSearch = {}, onHelp = {}) }
}

/** Un bac sans lot : un vrai écran, avec quoi faire ensuite. */
@Preview(widthDp = 360, heightDp = 900)
@Composable
internal fun EmptyTankPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val empty = TankSheet(TankOverview(round, null), FeedingChoices(), emptyList(), emptyMap())
    ScreenPreviewFrame(mode) { TankDetailContent(TankDetailUiState.Ready(empty), onBack = {}, onSearch = {}, onHelp = {}) }
}
