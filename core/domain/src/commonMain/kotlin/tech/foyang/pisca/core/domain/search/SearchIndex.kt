package tech.foyang.pisca.core.domain.search

/**
 * L'index en mémoire du contenu fixe : actions, réglages, articles d'aide (ADR-013 §1). Il est
 * construit une fois, au démarrage, depuis le registre ; moins de 300 entrées.
 *
 * **Correspondance**, pour chaque terme de la requête : début d'un mot, puis mot qui le contient,
 * puis mot proche (distance d'édition ≤ 1, termes de 4 lettres et plus, comparés au mot entier ou à
 * son début). Tous les termes doivent trouver un mot. **Score** : la qualité de la correspondance
 * d'abord, puis le champ où elle se trouve (titre, puis mots-clés, puis texte). À score égal, l'ordre
 * du registre est gardé.
 */
public class SearchIndex(
    entries: List<SearchEntry>,
) {
    private val indexed: List<Indexed> = entries.map(::Indexed)

    init {
        val duplicates = entries.groupBy { it.id }.filterValues { it.size > 1 }.keys
        require(duplicates.isEmpty()) { "Identifiants de recherche en double : ${duplicates.sorted()}" }
    }

    public val size: Int get() = indexed.size

    /** Les résultats groupés, dans l'ordre de [SearchGroup], [MAX_PER_GROUP] au plus par groupe. */
    public fun search(query: String): List<SearchSection> = group(rank(SearchText.words(query), indexed))

    /**
     * Les candidats d'une source de données, filtrés et classés par la même règle, groupés avec le
     * contenu fixe (ADR-013 §2 et §3).
     */
    public fun searchWith(
        query: String,
        candidates: List<SearchEntry>,
    ): List<SearchSection> {
        val terms = SearchText.words(query)
        return group(rank(terms, indexed) + rank(terms, candidates.map(::Indexed)))
    }

    private fun rank(
        terms: List<String>,
        pool: List<Indexed>,
    ): List<Scored> {
        if (terms.isEmpty()) return emptyList()
        return pool.mapIndexedNotNull { order, item -> item.score(terms)?.let { Scored(item.entry, it, order) } }
    }

    private fun group(scored: List<Scored>): List<SearchSection> =
        SearchGroup.entries.mapNotNull { group ->
            scored
                .filter { it.entry.group == group }
                .sortedWith(compareByDescending<Scored> { it.score }.thenBy { it.order })
                .take(MAX_PER_GROUP)
                .takeIf { it.isNotEmpty() }
                ?.let { best -> SearchSection(group, best.map { it.entry }) }
        }

    private class Scored(
        val entry: SearchEntry,
        val score: Int,
        val order: Int,
    )

    private class Indexed(
        val entry: SearchEntry,
    ) {
        private val fields: List<List<String>> =
            listOf(SearchText.words(entry.title), SearchText.words(entry.keywords), SearchText.words(entry.text))

        /** `null` si un terme ne trouve aucun mot. */
        fun score(terms: List<String>): Int? {
            var total = 0
            for (term in terms) {
                total += best(term) ?: return null
            }
            return total
        }

        private fun best(term: String): Int? {
            var best: Int? = null
            fields.forEachIndexed { field, words ->
                val quality = words.maxOfOrNull { quality(term, it) } ?: Match.None
                if (quality > Match.None) {
                    val score = quality.ordinal * fields.size + (fields.size - 1 - field)
                    best = maxOf(best ?: score, score)
                }
            }
            return best
        }

        private fun quality(
            term: String,
            word: String,
        ): Match =
            when {
                word.startsWith(term) -> Match.Prefix

                word.contains(term) -> Match.Contains

                term.length >= MIN_FUZZY_LENGTH &&
                    (SearchText.withinOneEdit(term, word) || SearchText.withinOneEdit(term, word.take(term.length))) -> Match.Near

                else -> Match.None
            }
    }

    /** Comment un terme trouve un mot, du moins bon au meilleur : l'ordre fait le classement (ADR-013 §2). */
    private enum class Match { None, Near, Contains, Prefix }

    public companion object {
        /** Au plus cinq résultats par groupe (ADR-013 §3). */
        public const val MAX_PER_GROUP: Int = 5

        /** Une faute de frappe n'est pardonnée qu'à partir de quatre lettres (composants.md §9). */
        public const val MIN_FUZZY_LENGTH: Int = 4

        /** L'index du registre : chaque contributeur est lu une fois. */
        public suspend fun build(contributors: List<SearchContributor>): SearchIndex = SearchIndex(contributors.flatMap { it.entries() })
    }
}
