package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType

/** L'accueil d'une première ouverture : un bac décrit, l'espèce provisoire du pack. */
internal val welcomePreviewState =
    WelcomeUiState(
        countries = listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS")),
        species = listOf(SpeciesChoice("clarias-gariepinus", mapOf("fr" to "Silure africain (Clarias)"), provisional = true)),
        countryCode = "CM",
        speciesId = "clarias-gariepinus",
        farmName = "Ferme Mbouda",
        tanks = listOf(TankDraft("Bac 1", TankType.Tarp, TankShape.Rectangular(400, 300, 100))),
    )

@Preview(widthDp = 360, heightDp = 1600)
@Composable
internal fun WelcomePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) { WelcomeContent(welcomePreviewState, object : WelcomeActions {}) }
}

/** Après « Commencer » : un bac rond sans diamètre, et l'enregistrement qui a échoué. */
@Preview(widthDp = 360, heightDp = 1600)
@Composable
internal fun WelcomeProblemsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val state =
        welcomePreviewState.copy(
            tanks = listOf(TankDraft("Bac 1", TankType.Pond, TankShape.Round(0, 80))),
            measuringBoxGrams = 0,
            problems = listOf(WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive)), WelcomeProblem.MeasuringBoxNotPositive),
            saveFailed = true,
        )
    ScreenPreviewFrame(mode) { WelcomeContent(state, object : WelcomeActions {}) }
}
