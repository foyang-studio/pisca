package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_country_cm
import tech.foyang.pisca.feature.settings.resources.welcome_country_cm_detail
import tech.foyang.pisca.feature.settings.resources.welcome_species_provisional

@Composable
internal fun CountryChoices(
    state: WelcomeUiState,
    actions: WelcomeActions,
) {
    state.countries.forEach { country ->
        ChoiceRow(country.title(), country.detail(), country.code == state.countryCode, { actions.country(country.code) })
    }
}

@Composable
internal fun SpeciesChoices(
    state: WelcomeUiState,
    actions: WelcomeActions,
) {
    state.species.forEach { species ->
        ChoiceRow(
            title = species.displayName(),
            detail = if (species.provisional) stringResource(Res.string.welcome_species_provisional) else null,
            selected = species.id == state.speciesId,
            onSelect = { actions.species(species.id) },
        )
    }
}

/** Le nom du pays dans la langue de l'app ; un pays sans traduction garde son code. */
@Composable
internal fun CountryChoice.title(): String = if (code == CAMEROON) stringResource(Res.string.welcome_country_cm) else code

@Composable
internal fun CountryChoice.detail(): String? = if (code == CAMEROON) stringResource(Res.string.welcome_country_cm_detail) else null

/** Le nom français de l'espèce, puis l'anglais, puis le latin, puis son identifiant. */
internal fun SpeciesChoice.displayName(): String = names["fr"] ?: names["en"] ?: names["latin"] ?: id

private const val CAMEROON = "CM"
