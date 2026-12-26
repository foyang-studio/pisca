package tech.foyang.pisca.core.domain.search

/**
 * Le registre de la recherche (modules.md §3) : chaque feature déclare ses actions, ses réglages ou
 * ses articles par un contributeur, enregistré dans Koin. La recherche ne connaît aucune feature.
 */
public fun interface SearchContributor {
    public suspend fun entries(): List<SearchEntry>
}
