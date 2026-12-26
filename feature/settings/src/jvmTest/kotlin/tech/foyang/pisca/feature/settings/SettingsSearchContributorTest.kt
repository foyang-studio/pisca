package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.domain.search.SearchIndex
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.route
import tech.foyang.pisca.feature.settings.search.SettingsSearchContributor
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsSearchContributorTest {
    @Test
    fun `l'écran et chaque réglage entrent dans la recherche, et ouvrent leur rubrique en évidence (CA-04_2)`() =
        runTest {
            val entries = SettingsSearchContributor().entries()
            assertEquals(listOf("screen:settings") + SettingKey.entries.map { "setting:${it.name}" }, entries.map { it.id })
            assertEquals(listOf(Route.Settings) + SettingKey.entries.map { it.route() }, entries.map { it.route })
            assertEquals(setOf(SearchGroup.Settings), entries.map { it.group }.toSet())
        }

    @Test
    fun `les mots du terrain, en français comme en anglais, trouvent le bon réglage`() =
        runTest {
            val index = SearchIndex.build(listOf(SettingsSearchContributor()))

            fun first(query: String) =
                index
                    .search(query)
                    .first()
                    .entries
                    .first()
                    .id
            assertEquals("setting:TextSize", first("grand texte"))
            assertEquals("setting:TextSize", first("font size"))
            assertEquals("setting:TypePairing", first("police"))
            assertEquals("setting:Theme", first("sombre"))
            assertEquals("setting:Palette", first("couleurs"))
            assertEquals("screen:settings", first("paramètres"))
            assertEquals("setting:FarmName", first("nom"))
            assertEquals("setting:Country", first("monnaie"))
            assertEquals("setting:Species", first("silure"))
            assertEquals("setting:Cycle", first("cycle"))
            assertEquals("setting:Tanks", first("bac"))
            assertEquals("setting:MeasuringBox", first("boite"))
        }
}
