package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.domain.search.SearchIndex
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.settings.search.SettingsSearchContributor
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsSearchContributorTest {
    @Test
    fun `chaque réglage entre dans la recherche et ouvre l'Apparence en évidence (CA-04_2)`() =
        runTest {
            val entries = SettingsSearchContributor().entries()
            assertEquals(SettingKey.entries.map { "setting:${it.name}" }, entries.map { it.id })
            assertEquals(SettingKey.entries.map { Route.Appearance(highlight = it) }, entries.map { it.route })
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
        }
}
