package tech.foyang.pisca.feature.help.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tech.foyang.pisca.core.domain.search.DataSearchSource
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.search.SearchEngine
import tech.foyang.pisca.core.domain.search.SearchIndex
import tech.foyang.pisca.feature.help.HelpArticles

/**
 * La recherche unique (US-04). L'index est construit à l'ouverture, depuis le registre : les textes sont
 * ceux de la langue courante. Chaque frappe remplace la recherche précédente, sans animation (§9).
 *
 * @param computing où se font l'index et la recherche : jamais sur le fil principal (ENF-3.4).
 */
public class SearchViewModel(
    private val contributors: List<SearchContributor>,
    private val computing: CoroutineDispatcher,
    private val sources: List<DataSearchSource> = emptyList(),
) : ViewModel() {
    private val mutableState = MutableStateFlow(SearchUiState(suggestions = SUGGESTED.mapNotNull(HelpArticles::article)))
    public val state: StateFlow<SearchUiState> = mutableState.asStateFlow()
    private var engine: SearchEngine? = null
    private var running: Job? = null

    init {
        viewModelScope.launch {
            engine = withContext(computing) { SearchEngine(SearchIndex.build(contributors), sources) }
            mutableState.update { it.copy(ready = true) }
            search(mutableState.value.query)
        }
    }

    public fun setQuery(query: String) {
        mutableState.update { it.copy(query = query) }
        search(query)
    }

    private fun search(query: String) {
        val current = engine ?: return
        running?.cancel()
        running =
            viewModelScope.launch {
                val sections = withContext(computing) { current.search(query) }
                mutableState.update { if (it.query == query) it.copy(sections = sections) else it }
            }
    }

    private companion object {
        /** Trois articles utiles au champ vide (composants.md §9). */
        val SUGGESTED = listOf("welcome", "appearance", "search")
    }
}
