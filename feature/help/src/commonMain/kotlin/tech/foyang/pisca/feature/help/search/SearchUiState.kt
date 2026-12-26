package tech.foyang.pisca.feature.help.search

import tech.foyang.pisca.core.domain.search.SearchSection
import tech.foyang.pisca.feature.help.HelpArticle

/**
 * La recherche en cours (composants.md §9).
 *
 * @property ready l'index est construit ; avant, aucun résultat n'est annoncé comme absent.
 * @property sections les résultats, groupés dans l'ordre Actions, Réglages, Données, Aide.
 * @property suggestions ce que montre le champ vide : des articles utiles (pas d'historique en v1).
 */
public data class SearchUiState(
    val query: String = "",
    val ready: Boolean = false,
    val sections: List<SearchSection> = emptyList(),
    val suggestions: List<HelpArticle> = emptyList(),
) {
    /** Rien trouvé pour une requête tapée : l'écran propose l'Aide. */
    val nothingFound: Boolean get() = ready && query.isNotBlank() && sections.isEmpty()

    /** Le nombre de résultats, que TalkBack annonce. */
    val resultCount: Int get() = sections.sumOf { it.entries.size }
}
