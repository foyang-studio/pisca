package tech.foyang.pisca.core.domain.engine

import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.model.species.SpeciesParameters
import tech.foyang.pisca.core.packs.EmbeddedPacks
import tech.foyang.pisca.core.packs.PackLoader
import tech.foyang.pisca.core.packs.species.SpeciesPackReader
import java.io.File

/** Le SpeciesPack embarqué, lu comme l'application le lit : les golden tests tournent sur ses valeurs. */
object RealSpeciesPack {
    private const val PACKS = "core/packs/src/commonMain/composeResources/files/packs"

    val parameters: SpeciesParameters by lazy {
        val loader = PackLoader { path -> (File("../../$PACKS/$path").takeIf { it.exists() } ?: File("$PACKS/$path")).readBytes() }
        SpeciesPackReader.read(runBlocking { loader.load(EmbeddedPacks.SPECIES_CLARIAS) })
    }
}
