package tech.foyang.pisca.core.packs

import tech.foyang.pisca.core.domain.stocking.FarmPacks
import tech.foyang.pisca.core.domain.stocking.SpeciesModel
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.packs.species.SpeciesPackReader

/** Les packs embarqués, cherchés par l'identifiant que porte la ferme. */
public class EmbeddedFarmPacks(
    private val catalog: WelcomeCatalog = PackWelcomeCatalog(),
    private val loader: PackLoader = EmbeddedPacks.loader,
    private val speciesPacks: List<String> = listOf(EmbeddedPacks.SPECIES_CLARIAS),
) : FarmPacks {
    override suspend fun species(speciesId: String): SpeciesModel? =
        speciesPacks.map { loader.load(it) }.find { it.id == speciesId }?.let { pack ->
            SpeciesModel(
                names = catalog.species().first { it.id == speciesId }.names,
                parameters = SpeciesPackReader.read(pack),
                stockingWeightG = SpeciesPackReader.stockingWeightG(pack),
            )
        }

    override suspend fun currency(countryCode: String): CurrencyCode? =
        catalog.countries().find { it.code == countryCode }?.let { CurrencyCode.of(it.currencyCode) }
}
