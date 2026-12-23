package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.FarmId

/**
 * L'accueil en cours (US-01 à US-03). Chaque question a sa réponse par défaut (CA-01.1) : le premier
 * pays et la première espèce du catalogue, un cycle pas encore commencé, aucune boîte. Le nom de la
 * ferme est facultatif et commence vide : il n'a pas de réponse par défaut.
 *
 * @property problems ce qu'il reste à corriger, rempli seulement après une tentative de [WelcomeViewModel.submit].
 * @property saveFailed l'enregistrement a échoué ; les réponses restent, et l'écran propose de réessayer.
 * @property completed la ferme créée : l'écran passe alors à Aujourd'hui.
 */
public data class WelcomeUiState(
    val countries: List<CountryChoice> = emptyList(),
    val species: List<SpeciesChoice> = emptyList(),
    val countryCode: String? = null,
    val speciesId: String? = null,
    val cycleStarted: Boolean = false,
    val farmName: String = "",
    val farmNameMaxLength: Int = FarmRules.MAX_NAME_LENGTH,
    val measuringBoxGrams: Int? = null,
    val tanks: List<TankDraft> = emptyList(),
    val problems: List<WelcomeProblem> = emptyList(),
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val completed: FarmId? = null,
) {
    val loaded: Boolean get() = countryCode != null && speciesId != null

    val selectedSpecies: SpeciesChoice? get() = species.firstOrNull { it.id == speciesId }
}
