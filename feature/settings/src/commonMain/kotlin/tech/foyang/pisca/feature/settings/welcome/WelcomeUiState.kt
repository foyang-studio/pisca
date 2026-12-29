package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.FarmId

/**
 * Le formulaire de la ferme : l'accueil en cours (US-01 à US-03), ou sa correction dans les paramètres
 * (ENF-8.4). Chaque question a sa réponse par défaut (CA-01.1) : le premier
 * pays et la première espèce du catalogue, un cycle pas encore commencé, aucune boîte. Le nom de la
 * ferme est facultatif et commence vide : il n'a pas de réponse par défaut.
 *
 * @property problems ce qu'il reste à corriger, rempli seulement après une tentative de [WelcomeViewModel.submit].
 * @property saveFailed l'enregistrement a échoué ; les réponses restent, et l'écran propose de réessayer.
 * @property completed la ferme créée : l'écran passe alors à Aujourd'hui.
 * @property initial les réponses enregistrées que l'on corrige ; `null` à l'accueil.
 * @property missing il n'y a pas encore de ferme à corriger.
 * @property pendingCountry le pays choisi, avant que l'utilisatrice accepte ce qu'il change.
 * @property attempted une tentative a montré des problèmes : ils suivent alors chaque correction.
 * @property step la question à l'écran ; l'accueil seul en change.
 * @property tankIndex le bac que décrit [WelcomeStep.Tank].
 * @property revisitingTank ce bac s'est ouvert depuis [WelcomeStep.Ready] : le retour y ramène.
 * @property saved la correction est enregistrée, et rien n'a changé depuis.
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
    val initial: FarmDraft? = null,
    val missing: Boolean = false,
    val pendingCountry: CountryChoice? = null,
    val saved: Boolean = false,
    val attempted: Boolean = false,
    val step: WelcomeStep = WelcomeStep.Farm,
    val tankIndex: Int = 0,
    val revisitingTank: Boolean = false,
) {
    val loaded: Boolean get() = countryCode != null && speciesId != null

    val selectedCountry: CountryChoice? get() = countries.firstOrNull { it.code == countryCode }

    /** Une correction attend d'être enregistrée. */
    val changed: Boolean get() = initial != null && toDraft() != initial

    val selectedSpecies: SpeciesChoice? get() = species.firstOrNull { it.id == speciesId }

    /** Les réponses, prêtes à être vérifiées ; `null` tant que le catalogue n'est pas lu. */
    internal fun toDraft(): FarmDraft? {
        val country = selectedCountry
        val species = speciesId
        return if (country == null || species == null) {
            null
        } else {
            FarmDraft(
                name = FarmRules.name(farmName),
                countryCode = country.code,
                timeZone = country.timeZone,
                speciesId = species,
                cycleStarted = cycleStarted,
                measuringBoxGrams = measuringBoxGrams,
                tanks = tanks,
            )
        }
    }
}
