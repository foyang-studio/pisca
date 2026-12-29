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

/** Un écran de l'accueil, dans l'état [state]. */
@Composable
private fun WelcomeFrame(
    mode: ScreenPreviewMode,
    state: WelcomeUiState,
) {
    ScreenPreviewFrame(mode) { WelcomeContent(state, object : WelcomeActions {}, object : WelcomeMoves {}) }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeFarmPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) = WelcomeFrame(mode, welcomePreviewState)

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeCyclePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) = WelcomeFrame(mode, welcomePreviewState.copy(step = WelcomeStep.Cycle))

/** Le jour où les packs offrent deux espèces, la question a son écran. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeSpeciesPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val hybrid = SpeciesChoice("hybride", mapOf("fr" to "Hybride"), provisional = true)
    WelcomeFrame(mode, welcomePreviewState.copy(species = welcomePreviewState.species + hybrid, step = WelcomeStep.Species))
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeTankPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) = WelcomeFrame(mode, welcomePreviewState.copy(step = WelcomeStep.Tank))

/** « Garder ce bac » sans diamètre : le dessin reste neutre, et l'écran dit quoi écrire. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeTankProblemPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val tank = TankDraft("Bac 1", TankType.Pond, TankShape.Round(0, 80))
    val problems = listOf(WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive)))
    WelcomeFrame(mode, welcomePreviewState.copy(step = WelcomeStep.Tank, tanks = listOf(tank), problems = problems, attempted = true))
}

/** La hauteur qui reste au-dessus du clavier : le bac se range à côté de son volume. */
@Preview(widthDp = 360, heightDp = 400)
@Composable
internal fun WelcomeTankKeyboardPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) = WelcomeFrame(mode, welcomePreviewState.copy(step = WelcomeStep.Tank))

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeReadyPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val round = TankDraft("Bac 2", TankType.Concrete, TankShape.Round(80, 100))
    WelcomeFrame(mode, welcomePreviewState.copy(step = WelcomeStep.Ready, tanks = welcomePreviewState.tanks + round))
}

/** Après « Commencer » : un bac sans dimensions, une boîte sans poids, et l'enregistrement qui a échoué. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun WelcomeReadyProblemsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val state =
        welcomePreviewState.copy(
            step = WelcomeStep.Ready,
            tanks = listOf(TankDraft("Bac 1", TankType.Pond, TankShape.Round(0, 80))),
            measuringBoxGrams = 0,
            problems = listOf(WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive)), WelcomeProblem.MeasuringBoxNotPositive),
            saveFailed = true,
            attempted = true,
        )
    WelcomeFrame(mode, state)
}
