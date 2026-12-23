package tech.foyang.pisca.core.domain.welcome

/** Ce que l'accueil propose, lu dans les packs embarqués : aucun réseau (CA-01.3). */
public interface WelcomeCatalog {
    public suspend fun countries(): List<CountryChoice>

    public suspend fun species(): List<SpeciesChoice>
}
