package tech.foyang.pisca.feature.settings.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem

/**
 * Le formulaire de la ferme, commun à l'accueil (E1) et aux paramètres (ENF-8.4). Il ne calcule rien : les
 * règles sont dans les cas d'usage (R5). Les problèmes ne s'affichent qu'après une tentative, puis se mettent à
 * jour à chaque correction.
 */
public open class FarmFormViewModel internal constructor(
    private val catalog: WelcomeCatalog,
    private val source: FarmFormSource,
    /** Reçoit la panne d'un enregistrement raté, pour le journal de plantage local (ENF-7). */
    private val onSaveFailure: (Throwable) -> Unit,
) : ViewModel() {
    private val mutableState = MutableStateFlow(WelcomeUiState())
    public val state: StateFlow<WelcomeUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val countries = catalog.countries()
            val species = catalog.species()
            val stored = source.read()
            val left = source.resume()
            mutableState.update { current ->
                val answers = if (left == null) current else current.resuming(left)
                val ready =
                    answers.copy(
                        countries = countries,
                        species = species,
                        countryCode =
                            answers.countryCode?.takeIf { code -> countries.any { it.code == code } } ?: countries.firstOrNull()?.code,
                        speciesId = answers.speciesId?.takeIf { id -> species.any { it.id == id } } ?: species.firstOrNull()?.id,
                        missing = source.correcting && stored == null,
                    )
                if (stored == null) ready else ready.showing(stored)
            }
        }
    }

    /** Facultatif : un nom laissé vide n'empêche rien (CA-01.1). */
    public fun setFarmName(name: String): Unit = edit { it.copy(farmName = name) }

    /** À l'accueil, le choix vaut aussitôt ; dans les paramètres, il attend [answerCountry]. */
    public fun selectCountry(code: String) {
        val choice =
            state.value.countries
                .firstOrNull { it.code == code } ?: return
        when {
            !source.correcting -> edit { it.copy(countryCode = code) }
            code == state.value.countryCode -> answerCountry(accepted = false)
            else -> mutableState.update { it.copy(pendingCountry = choice) }
        }
    }

    /** La réponse à « changer de pays ? » : le pays en attente vaut, ou il est oublié. */
    public fun answerCountry(accepted: Boolean) {
        if (accepted) {
            edit { it.copy(countryCode = it.pendingCountry?.code ?: it.countryCode, pendingCountry = null) }
        } else {
            mutableState.update { it.copy(pendingCountry = null) }
        }
    }

    public fun selectSpecies(id: String): Unit =
        edit { state -> state.copy(speciesId = id.takeIf { s -> state.species.any { it.id == s } } ?: state.speciesId) }

    public fun setCycleStarted(started: Boolean): Unit = edit { it.copy(cycleStarted = started) }

    /** `null` : pas de boîte (CA-03.1). */
    public fun setMeasuringBox(grams: Int?): Unit = edit { it.copy(measuringBoxGrams = grams) }

    /** [change] part toujours des bacs les plus récents : deux saisies rapprochées ne s'effacent pas. */
    public fun changeTanks(change: (List<TankDraft>) -> List<TankDraft>): Unit = edit { it.copy(tanks = change(it.tanks)) }

    /**
     * Enregistre le formulaire, ou montre ce qu'il faut corriger ; rien n'est écrit tant qu'un problème
     * reste. Si l'enregistrement échoue, [WelcomeUiState.saveFailed] passe à vrai et les réponses
     * restent : un nouvel appel réessaie. L'écriture est une seule transaction, donc rien n'est resté.
     */
    public fun submit() {
        val current = mutableState.value
        val draft = current.toDraft() ?: return
        val problems = source.problems(draft)
        if (problems.isNotEmpty() || current.saving) {
            mutableState.update { it.copy(problems = problems, attempted = true) }
            return
        }
        mutableState.update { it.copy(problems = emptyList(), attempted = true, saving = true, saveFailed = false) }
        viewModelScope.launch {
            val done = attempt(onSaveFailure) { finish(draft) }
            if (!done) mutableState.update { it.copy(saving = false, saveFailed = true) }
        }
    }

    /**
     * Après une correction, le formulaire montre ce que l'enregistrement a rendu : un bac neuf y a son identifiant, et ne
     * sera pas recréé. Rien n'est relu : une relecture qui échoue ferait passer pour perdu ce qui est enregistré.
     */
    private suspend fun finish(draft: FarmDraft) {
        val (created, stored) = source.save(draft)
        mutableState.update {
            val saved = it.copy(saving = false, attempted = false, completed = created, saved = stored != null)
            if (stored == null) saved else saved.showing(stored)
        }
    }

    /** Change d'écran, sans toucher aux réponses ; [change] reçoit tout ce qu'il reste à corriger. */
    internal fun move(change: WelcomeUiState.(List<WelcomeProblem>) -> WelcomeUiState): Unit =
        mutableState.update { if (it.saving) it else it.change(it.toDraft()?.let(source::problems).orEmpty()) }

    /** Pendant l'enregistrement, le formulaire ne bouge pas : le résultat effacerait la saisie. */
    private fun edit(change: (WelcomeUiState) -> WelcomeUiState) {
        mutableState.update { state ->
            if (state.saving) return@update state
            val next = change(state).copy(saved = false)
            if (next.attempted) next.copy(problems = next.toDraft()?.let(source::problems).orEmpty()) else next
        }
    }
}

/** Le formulaire sur les réponses enregistrées [stored]. */
private fun WelcomeUiState.showing(stored: FarmDraft): WelcomeUiState =
    copy(
        farmName = stored.name.orEmpty(),
        countryCode = stored.countryCode,
        speciesId = stored.speciesId,
        cycleStarted = stored.cycleStarted,
        measuringBoxGrams = stored.measuringBoxGrams,
        tanks = stored.tanks,
        initial = stored,
        pendingCountry = null,
    )

/**
 * Faux si [block] a échoué. Toute panne du stockage est rattrapée : ses types vivent dans `core:data`, que ce
 * module ne voit pas, et l'écran doit rester utilisable pour réessayer. La panne n'est pas perdue, elle part à
 * [onFailure] ; l'annulation de la coroutine, elle, n'est jamais rattrapée.
 */
@Suppress("TooGenericExceptionCaught")
private suspend fun attempt(
    onFailure: (Throwable) -> Unit,
    block: suspend () -> Unit,
): Boolean =
    try {
        block()
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        onFailure(failure)
        false
    }
