package tech.foyang.pisca.core.domain.search

/**
 * La recherche unique : le contenu fixe en mémoire, fusionné avec les données des [sources]
 * (ADR-013 option C). Hors ligne par construction : aucune source ne quitte l'appareil (CA-04.3).
 */
public class SearchEngine(
    private val index: SearchIndex,
    private val sources: List<DataSearchSource> = emptyList(),
) {
    public suspend fun search(query: String): List<SearchSection> {
        val terms = SearchText.words(query)
        if (terms.isEmpty()) return emptyList()
        val candidates = sources.flatMap { it.candidates(terms, DATA_CANDIDATES) }
        return index.searchWith(query, candidates)
    }

    public companion object {
        /** La tolérance aux fautes porte sur les 50 premiers candidats de chaque source (ADR-013 §2). */
        public const val DATA_CANDIDATES: Int = 50
    }
}
