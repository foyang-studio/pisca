package tech.foyang.pisca.feature.bacs.feeding

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.feeding.FeedingDesk
import tech.foyang.pisca.core.domain.feeding.FeedingEntry
import tech.foyang.pisca.core.domain.feeding.FeedingProblem
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.tank.CurrentBatch
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.pack.PackStatus
import tech.foyang.pisca.core.model.pack.PackValue
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.MealParameters
import tech.foyang.pisca.core.model.species.SatietyPreset

private fun <T> example(value: T) = PackValue(value, status = PackStatus.Hypothesis)

private val hours = listOf(7, 11, 15, 19).map { LocalTime(it, 0) }

private val meals =
    MealParameters(
        defaultTimes = mapOf(hours.size to hours),
        defaultMode = example(FeedingMode.Satiety),
        satietyPresets = listOf(SatietyPreset("day", hours)),
        defaultPresetId = "day",
        habitLookbackDays = example(7),
        minIntervalMinutes = example(60),
        adjustStepBoxes = example(checkNotNull(ExactDecimal.parse("0.5"))),
        defaultWaterTempC = example(27.0),
    )

private val tank = Tank(TankId.new(), FarmId.new(), "Bac 1", TankType.Tarp, TankShape.Known(10_000), 10_000, FeedingMode.Satiety)

/** Un lot dont l'effectif n'est pas connu : les méthodes qui calculent le disent. */
private val uncounted =
    CurrentBatch(
        Batch(BatchId.new(), tank.farmId, BatchDraft(tank.id, LocalDate(2026, 12, 17))),
        today = LocalDate(2026, 12, 29),
        day = 12,
        speciesNames = emptyMap(),
        stock = StockReading.Unknown(atLeast = null),
    )

private val bowl = FeedingUnit(PiscaId.new(), "bol")

internal val previewDesk =
    FeedingDesk(TankOverview(tank, uncounted), meals, FeedingChoices(), listOf(bowl, FeedingUnit(PiscaId.new(), null, measuringBox = true)))

private fun form(
    change: (FeedingEntry) -> FeedingEntry = {
        it
    },
) = FeedingUiState(FeedingPhase.Form, previewDesk, change(previewDesk.start))

internal val previewQuantities =
    form { entry ->
        previewDesk
            .choose(entry, FeedingMode.OwnQuantities)
            .withUnit(bowl.id.value)
            .withAmount(hours.first(), 3)
            .withAmount(hours.last(), 4)
    }.copy(problems = setOf(FeedingProblem.QuantityMissing), attempted = true)

internal object IdleFeedingActions : FeedingActions {
    override fun edit(change: (FeedingEntry) -> FeedingEntry) = Unit

    override fun choose(mode: FeedingMode) = Unit

    override fun ask(answers: List<Boolean>) = Unit

    override fun submit() = Unit

    override fun retry() = Unit
}

/** Un bac que personne n'a réglé : ce qui est montré est une proposition. */
@Preview(widthDp = 360, heightDp = 1500)
@Composable
internal fun FeedingProposedPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(form(), IdleFeedingActions) }
}

/** « Mes quantités », après un premier essai incomplet. */
@Preview(widthDp = 360, heightDp = 1900)
@Composable
internal fun FeedingQuantitiesPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(previewQuantities, IdleFeedingActions) }
}

/** « Ration calculée » sans effectif connu. */
@Preview(widthDp = 360, heightDp = 1700)
@Composable
internal fun FeedingCalculatedPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(form { previewDesk.choose(it, FeedingMode.Calculated) }, IdleFeedingActions) }
}

/** « Je ne sais pas » : la première question. */
@Preview(widthDp = 360, heightDp = 1100)
@Composable
internal fun FeedingAskPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(form().copy(answers = emptyList()), IdleFeedingActions) }
}

/** Trois « non » : la méthode proposée, et pourquoi. */
@Preview(widthDp = 360, heightDp = 1300)
@Composable
internal fun FeedingAdvicePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(form().copy(answers = listOf(false, false, false)), IdleFeedingActions) }
}

/** La ferme ne se lit pas. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun FeedingUnreadablePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FeedingContent(FeedingUiState(FeedingPhase.Unreadable), IdleFeedingActions) }
}

/** Changer une heure. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun TimeDialogPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { TimeDialog(hours.first(), hours.drop(1), onClose = {}, onPick = {}) }
}

/** Remplir la journée. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun FillDialogPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { FillDialog(previewDesk, hours, onClose = {}, onFill = {}) }
}
