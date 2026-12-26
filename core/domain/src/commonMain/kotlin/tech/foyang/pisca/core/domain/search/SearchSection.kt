package tech.foyang.pisca.core.domain.search

/** Les résultats d'un groupe, du meilleur au moins bon ; jamais vide. */
public data class SearchSection(
    val group: SearchGroup,
    val entries: List<SearchEntry>,
)
