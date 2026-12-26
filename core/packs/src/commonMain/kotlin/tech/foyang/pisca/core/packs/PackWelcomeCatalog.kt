package tech.foyang.pisca.core.packs

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog

/**
 * Le catalogue de l'accueil, lu dans les packs pays et espèce. Une espèce est provisoire si son pack
 * porte `status = provisional` (CA-01.4).
 */
public class PackWelcomeCatalog(
    private val loader: PackLoader = EmbeddedPacks.loader,
    private val countryPacks: List<String> = listOf(EmbeddedPacks.COUNTRY_CM),
    private val speciesPacks: List<String> = listOf(EmbeddedPacks.SPECIES_CLARIAS),
) : WelcomeCatalog {
    override suspend fun countries(): List<CountryChoice> =
        countryPacks.map { path ->
            val content = loader.load(path).content
            val locale = content.getValue("locale").jsonObject
            CountryChoice(
                code = locale.text("country"),
                currencyCode = locale.getValue("currency").jsonObject.text("code"),
                defaultLanguage = locale.text("defaultLanguage"),
                timeZone = locale.text("timeZone"),
                taxRegime = content.getValue("tax").jsonObject.text("regime"),
            )
        }

    override suspend fun species(): List<SpeciesChoice> =
        speciesPacks.map { path ->
            val pack = loader.load(path)
            SpeciesChoice(
                id = pack.id,
                names =
                    pack.content
                        .getValue("names")
                        .jsonObject
                        .mapValues { (it.value as JsonPrimitive).content },
                provisional = pack.content.text("status") == PROVISIONAL,
            )
        }

    private fun JsonObject.text(key: String): String = (getValue(key) as JsonPrimitive).content

    private companion object {
        const val PROVISIONAL = "provisional"
    }
}
