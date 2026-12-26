package tech.foyang.pisca.feature.settings.search

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.search.SearchEntry
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.settings_search_palette
import tech.foyang.pisca.feature.settings.resources.settings_search_palette_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_text_size
import tech.foyang.pisca.feature.settings.resources.settings_search_text_size_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_theme
import tech.foyang.pisca.feature.settings.resources.settings_search_theme_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_type_pairing
import tech.foyang.pisca.feature.settings.resources.settings_search_type_pairing_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_where

/**
 * Chaque réglage livré dans la recherche unique (groupe Réglages) : un résultat ouvre la rubrique
 * Apparence et met le réglage en évidence (CA-04.2).
 */
public class SettingsSearchContributor : SearchContributor {
    override suspend fun entries(): List<SearchEntry> {
        val where = getString(Res.string.settings_search_where)
        return SettingKey.entries.map { key ->
            val (title, keywords) = key.texts()
            SearchEntry(
                id = "$ID_PREFIX${key.name}",
                group = SearchGroup.Settings,
                title = getString(title),
                keywords = getString(keywords),
                text = where,
                route = Route.Appearance(highlight = key),
            )
        }
    }

    public companion object {
        /** Préfixe des identifiants de recherche des réglages. */
        public const val ID_PREFIX: String = "setting:"
    }
}

private fun SettingKey.texts(): Pair<StringResource, StringResource> =
    when (this) {
        SettingKey.Theme -> Res.string.settings_search_theme to Res.string.settings_search_theme_keywords
        SettingKey.Palette -> Res.string.settings_search_palette to Res.string.settings_search_palette_keywords
        SettingKey.TypePairing -> Res.string.settings_search_type_pairing to Res.string.settings_search_type_pairing_keywords
        SettingKey.TextSize -> Res.string.settings_search_text_size to Res.string.settings_search_text_size_keywords
    }
