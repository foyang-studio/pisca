package tech.foyang.pisca.feature.stocking

import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.domain.stocking.SpeciesModel
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks

/** Le vrai modèle embarqué : les images montrent ce que l'app calcule, pas des chiffres recopiés. */
internal object RealSpecies {
    val clarias: SpeciesModel by lazy { checkNotNull(runBlocking { EmbeddedFarmPacks().species("clarias-gariepinus") }) }
}
