package tech.foyang.pisca.feature.settings.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.model.Farm

/**
 * L'accueil de configuration (E1). Il ne calcule rien : les règles sont dans [CompleteWelcome] (R5).
 * Les problèmes ne s'affichent qu'après une tentative, puis se mettent à jour à chaque correction.
 */
public class WelcomeViewModel(
    private val catalog: WelcomeCatalog,
    private val completeWelcome: CompleteWelcome,
    /** Reçoit la panne d'un enregistrement raté, pour le journal de plantage local (ENF-7). */
    private val onSaveFailure: (Throwable) -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow(WelcomeUiState())
    public val state: StateFlow<WelcomeUiState> = mutableState.asStateFlow()
    private var attempted = false

    init {
        viewModelScope.launch {
            val countries = catalog.countries()
            val species = catalog.species()
            mutableState.update {
                it.copy(
                    countries = countries,
                    species = species,
                    countryCode = it.countryCode ?: countries.firstOrNull()?.code,
                    speciesId = it.speciesId ?: species.firstOrNull()?.id,
                )
            }
        }
    }

    /** Facultatif : un nom laissé vide n'empêche rien (CA-01.1). */
    public fun setFarmName(name: String): Unit = edit { it.copy(farmName = name) }

    public fun selectCountry(code: String): Unit =
        edit { state ->
            state.copy(
                countryCode =
                    code.takeIf { c -> state.countries.any { it.code == c } } ?: state.countryCode,
            )
        }

    public fun selectSpecies(id: String): Unit =
        edit { state ->
            state.copy(
                speciesId =
                    id.takeIf { s -> state.species.any { it.id == s } } ?: state.speciesId,
            )
        }

    public fun setCycleStarted(started: Boolean): Unit = edit { it.copy(cycleStarted = started) }

    /** `null` : pas de boîte (CA-03.1). */
    public fun setMeasuringBox(grams: Int?): Unit = edit { it.copy(measuringBoxGrams = grams) }

    public fun addTank(tank: TankDraft): Unit = edit { it.copy(tanks = it.tanks + tank) }

    public fun replaceTank(
        index: Int,
        tank: TankDraft,
    ): Unit = edit { state -> state.copy(tanks = state.tanks.mapIndexed { i, old -> if (i == index) tank else old }) }

    public fun removeTank(index: Int): Unit = edit { state -> state.copy(tanks = state.tanks.filterIndexed { i, _ -> i != index }) }

    /**
     * Enregistre l'accueil, ou montre ce qu'il faut corriger ; rien n'est écrit tant qu'un problème
     * reste. Si l'enregistrement échoue, [WelcomeUiState.saveFailed] passe à vrai et les réponses
     * restent : un nouvel appel réessaie. L'écriture est une seule transaction, donc rien n'est resté.
     */
    public fun submit() {
        val current = mutableState.value
        val draft = current.toDraft() ?: return
        attempted = true
        val problems = completeWelcome.problems(draft)
        if (problems.isNotEmpty() || current.saving) {
            mutableState.update { it.copy(problems = problems) }
            return
        }
        mutableState.update { it.copy(problems = emptyList(), saving = true, saveFailed = false) }
        viewModelScope.launch {
            val farm = completeWelcome.saveOrNull(draft, onSaveFailure)
            mutableState.update { it.copy(saving = false, saveFailed = farm == null, completed = farm?.id) }
        }
    }

    private fun edit(change: (WelcomeUiState) -> WelcomeUiState) {
        mutableState.update { state ->
            val next = change(state)
            if (attempted) next.copy(problems = next.toDraft()?.let(completeWelcome::problems).orEmpty()) else next
        }
    }

    /** `null` tant que le catalogue n'est pas lu. */
    private fun WelcomeUiState.toDraft(): FarmDraft? {
        val country = countries.firstOrNull { it.code == countryCode }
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

/**
 * L'accueil enregistré, ou `null` s'il a échoué. Toute panne du stockage est rattrapée : ses types
 * vivent dans `core:data`, que ce module ne voit pas, et l'écran doit rester utilisable pour
 * réessayer. La panne n'est pas perdue, elle part à [onFailure] ; l'annulation de la coroutine, elle,
 * n'est jamais rattrapée.
 */
@Suppress("TooGenericExceptionCaught")
private suspend fun CompleteWelcome.saveOrNull(
    draft: FarmDraft,
    onFailure: (Throwable) -> Unit,
): Farm? =
    try {
        invoke(draft)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        onFailure(failure)
        null
    }
