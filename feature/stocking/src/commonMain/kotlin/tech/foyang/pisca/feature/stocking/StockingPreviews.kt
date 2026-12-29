package tech.foyang.pisca.feature.stocking

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.stocking.Headcount
import tech.foyang.pisca.core.domain.stocking.SpeciesModel
import tech.foyang.pisca.core.domain.stocking.StockingDesk
import tech.foyang.pisca.core.domain.stocking.StockingEntry
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

private const val VOLUME = 4_000L

private val today = LocalDate.parse("2026-12-29")

private fun desk(species: SpeciesModel?): StockingDesk =
    StockingDesk(
        tank = Tank(TankId.new(), FarmId.new(), "Bac 1", TankType.Tarp, TankShape.Known(VOLUME), VOLUME, FeedingMode.Satiety),
        today = today,
        currency = CurrencyCode.XAF,
        species = species,
        underWay = true,
        occupied = false,
    )

/** L'exemple de CA-10.2, l'effectif dit à peu près. */
private val underWay =
    StockingEntry(
        underWay = true,
        stockedOn = LocalDate.parse("2026-07-20"),
        low = 220,
        high = 250,
        deaths = 22,
        soldWeightG = 24_000,
        soldTotal = 48_000,
        feedBags = 9,
        bagPrice = 19_500,
    )

private fun form(
    species: SpeciesModel?,
    entry: StockingEntry,
    attempted: Boolean = false,
): StockingUiState =
    desk(species).let { desk ->
        StockingUiState(
            phase = StockingPhase.Form,
            desk = desk,
            entry = entry,
            preview = desk.preview(entry),
            problems = if (attempted) desk.problems(entry) else emptyList(),
            attempted = attempted,
        )
    }

/** Ce que l'écran montre à l'ouverture d'un lot déjà en cours. */
@Preview(widthDp = 360, heightDp = 1500)
@Composable
internal fun StockingBlankPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
    species: SpeciesModel? = null,
) {
    ScreenPreviewFrame(mode) { StockingContent(form(species, desk(species).blank())) }
}

/** Un effectif à peu près, sans poids : la courbe du pack estime, et le dit (CA-10.3, CA-10.6). */
@Preview(widthDp = 360, heightDp = 2200)
@Composable
internal fun StockingUnderWayPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
    species: SpeciesModel? = null,
) {
    ScreenPreviewFrame(mode) { StockingContent(form(species, underWay)) }
}

/** Un lot neuf trop grand pour son bac : c'est dit avant d'enregistrer, sans l'empêcher (CA-11.3). */
@Preview(widthDp = 360, heightDp = 1700)
@Composable
internal fun StockingNewPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
    species: SpeciesModel? = null,
) {
    val entry = StockingEntry(underWay = false, stockedOn = today, stockedCount = 400, unitPrice = 150)
    ScreenPreviewFrame(mode) { StockingContent(form(species, entry)) }
}

/** Une reprise impossible : le calcul est montré, et la partie repliée s'ouvre sur ce qu'il faut corriger. */
@Preview(widthDp = 360, heightDp = 3000)
@Composable
internal fun StockingProblemsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
    species: SpeciesModel? = null,
) {
    val entry = underWay.copy(headcount = Headcount.FromStart, stockedCount = 300, deaths = 280, soldCount = 40, bagPrice = null)
    ScreenPreviewFrame(mode) { StockingContent(form(species, entry, attempted = true)) }
}

@Preview(widthDp = 360, heightDp = 1100)
@Composable
internal fun StockingSavedPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
    species: SpeciesModel? = null,
) {
    ScreenPreviewFrame(mode) { StockingContent(form(species, underWay).copy(phase = StockingPhase.Saved)) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
internal fun StockingOccupiedPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { StockingContent(StockingUiState(StockingPhase.Occupied, desk(species = null))) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
internal fun StockingUnreadablePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { StockingContent(StockingUiState(StockingPhase.Unreadable)) }
}
