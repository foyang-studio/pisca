package tech.foyang.pisca.core.domain.stocking

import tech.foyang.pisca.core.model.CurrencyCode

/** Ce que les packs embarqués savent d'une ferme : aucun réseau. */
public interface FarmPacks {
    /** Le modèle de l'espèce [speciesId] ; `null` si aucun pack ne la connaît. */
    public suspend fun species(speciesId: String): SpeciesModel?

    /** La devise du pays [countryCode] ; `null` si aucun pack ne le connaît. */
    public suspend fun currency(countryCode: String): CurrencyCode?
}
