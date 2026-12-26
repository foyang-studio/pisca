package tech.foyang.pisca.core.domain.search

/**
 * Les données qui grandissent (bacs, clients, ventes), cherchées en base par préfixe (ADR-013 §2).
 * Elle rend au plus [limit] candidats ; la tolérance aux fautes est appliquée ensuite par l'index.
 */
public fun interface DataSearchSource {
    public suspend fun candidates(
        tokens: List<String>,
        limit: Int,
    ): List<SearchEntry>
}
