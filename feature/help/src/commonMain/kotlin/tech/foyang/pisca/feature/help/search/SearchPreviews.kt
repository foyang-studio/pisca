package tech.foyang.pisca.feature.help.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewModeProvider
import tech.foyang.pisca.core.domain.search.SearchEntry
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.domain.search.SearchSection
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.help.HelpArticles

/** Le champ vide : les articles suggérés. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun SearchEmptyPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val state = SearchUiState(ready = true, suggestions = listOf("welcome", "appearance", "search").mapNotNull(HelpArticles::article))
    ScreenPreviewFrame(mode) { SearchContent(state, onQueryChange = {}, onOpen = {}, onBack = {}, onHelp = {}) }
}

/** « taille » : un réglage et un article, chacun dans son groupe. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun SearchResultsPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    val state =
        SearchUiState(
            query = "taille",
            ready = true,
            sections =
                listOf(
                    SearchSection(
                        SearchGroup.Settings,
                        listOf(
                            SearchEntry(
                                "setting:TextSize",
                                SearchGroup.Settings,
                                "Taille du texte",
                                "",
                                "Paramètres · Apparence",
                                Route.Appearance(SettingKey.TextSize),
                            ),
                        ),
                    ),
                    SearchSection(
                        SearchGroup.Help,
                        listOf(
                            SearchEntry(
                                "help:appearance",
                                SearchGroup.Help,
                                "Changer les couleurs, la police et la taille du texte",
                                "",
                                "Aide",
                                Route.HelpArticle("appearance"),
                            ),
                        ),
                    ),
                ),
        )
    ScreenPreviewFrame(mode) { SearchContent(state, onQueryChange = {}, onOpen = {}, onBack = {}, onHelp = {}) }
}

/** Une requête sans résultat : l'Aide est proposée. */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun SearchNothingPreview(
    @PreviewParameter(ScreenPreviewModeProvider::class) mode: ScreenPreviewMode,
) {
    ScreenPreviewFrame(mode) {
        SearchContent(SearchUiState(query = "zzz", ready = true), onQueryChange = {}, onOpen = {}, onBack = {}, onHelp = {})
    }
}
