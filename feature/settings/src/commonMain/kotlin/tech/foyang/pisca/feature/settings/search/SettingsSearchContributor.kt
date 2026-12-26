package tech.foyang.pisca.feature.settings.search

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.search.SearchEntry
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.route
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.settings_search_country
import tech.foyang.pisca.feature.settings.resources.settings_search_country_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_cycle
import tech.foyang.pisca.feature.settings.resources.settings_search_cycle_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_farm_name
import tech.foyang.pisca.feature.settings.resources.settings_search_farm_name_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_measuring_box
import tech.foyang.pisca.feature.settings.resources.settings_search_measuring_box_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_palette
import tech.foyang.pisca.feature.settings.resources.settings_search_palette_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_screen_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_screen_text
import tech.foyang.pisca.feature.settings.resources.settings_search_species
import tech.foyang.pisca.feature.settings.resources.settings_search_species_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_tanks
import tech.foyang.pisca.feature.settings.resources.settings_search_tanks_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_text_size
import tech.foyang.pisca.feature.settings.resources.settings_search_text_size_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_theme
import tech.foyang.pisca.feature.settings.resources.settings_search_theme_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_type_pairing
import tech.foyang.pisca.feature.settings.resources.settings_search_type_pairing_keywords
import tech.foyang.pisca.feature.settings.resources.settings_search_where
import tech.foyang.pisca.feature.settings.resources.settings_search_where_farm
import tech.foyang.pisca.feature.settings.resources.settings_title

/**
 * L'écran Paramètres et chaque réglage livré, dans la recherche unique (groupe Réglages) : un résultat ouvre
 * la rubrique du réglage et le met en évidence (CA-04.2).
 */
public class SettingsSearchContributor : SearchContributor {
    override suspend fun entries(): List<SearchEntry> {
        val appearance = getString(Res.string.settings_search_where)
        val farm = getString(Res.string.settings_search_where_farm)
        val screen =
            SearchEntry(
                id = SCREEN_ID,
                group = SearchGroup.Settings,
                title = getString(Res.string.settings_title),
                keywords = getString(Res.string.settings_search_screen_keywords),
                text = getString(Res.string.settings_search_screen_text),
                route = Route.Settings,
            )
        return listOf(screen) +
            SettingKey.entries.map { key ->
                val (title, keywords) = key.texts()
                val route = key.route()
                SearchEntry(
                    id = "$ID_PREFIX${key.name}",
                    group = SearchGroup.Settings,
                    title = getString(title),
                    keywords = getString(keywords),
                    text = if (route is Route.FarmSettings) farm else appearance,
                    route = route,
                )
            }
    }

    public companion object {
        /** Préfixe des identifiants de recherche des réglages. */
        public const val ID_PREFIX: String = "setting:"

        /** L'écran Paramètres lui-même. */
        public const val SCREEN_ID: String = "screen:settings"
    }
}

private fun SettingKey.texts(): Pair<StringResource, StringResource> =
    when (this) {
        SettingKey.Theme -> Res.string.settings_search_theme to Res.string.settings_search_theme_keywords
        SettingKey.Palette -> Res.string.settings_search_palette to Res.string.settings_search_palette_keywords
        SettingKey.TypePairing -> Res.string.settings_search_type_pairing to Res.string.settings_search_type_pairing_keywords
        SettingKey.TextSize -> Res.string.settings_search_text_size to Res.string.settings_search_text_size_keywords
        SettingKey.FarmName -> Res.string.settings_search_farm_name to Res.string.settings_search_farm_name_keywords
        SettingKey.Country -> Res.string.settings_search_country to Res.string.settings_search_country_keywords
        SettingKey.Species -> Res.string.settings_search_species to Res.string.settings_search_species_keywords
        SettingKey.Cycle -> Res.string.settings_search_cycle to Res.string.settings_search_cycle_keywords
        SettingKey.Tanks -> Res.string.settings_search_tanks to Res.string.settings_search_tanks_keywords
        SettingKey.MeasuringBox -> Res.string.settings_search_measuring_box to Res.string.settings_search_measuring_box_keywords
    }
