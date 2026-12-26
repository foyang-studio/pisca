package tech.foyang.pisca.feature.settings.farm

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.settings.welcome.WelcomeActions
import tech.foyang.pisca.feature.settings.welcome.welcomePreviewState

/** La ferme de l'accueil, enregistrée. */
private val stored = welcomePreviewState.copy(initial = welcomePreviewState.toDraft(), saved = true)

/** Ouverte par la recherche sur la boîte de mesure, une correction en attente. */
@Preview(widthDp = 360, heightDp = 1800)
@Composable
internal fun FarmSettingsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val state = stored.copy(measuringBoxGrams = 180, saved = false)
    ScreenPreviewFrame(mode) { FarmSettingsContent(state, object : WelcomeActions {}, SettingKey.MeasuringBox, onBack = {}) }
}

/** Un autre pays est choisi : ce qu'il change s'affiche avant qu'on l'accepte. Le second pays est un exemple. */
@Preview(widthDp = 360, heightDp = 1300)
@Composable
internal fun FarmCountryChangePreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val other = CountryChoice("KE", "KES", "en", "Africa/Nairobi", "TOT")
    val state = stored.copy(countries = stored.countries + other, pendingCountry = other)
    ScreenPreviewFrame(mode) { FarmSettingsContent(state, object : WelcomeActions {}, highlight = null, onBack = {}) }
}
