package tech.foyang.pisca.feature.help

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.feature.help.search.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @BeforeTest
    fun main() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `le champ vide suggère, une requête trouve l'article, une requête vide ne trouve rien à tort`() =
        runTest {
            val viewModel = SearchViewModel(listOf(HelpSearchContributor()))
            val empty = viewModel.state.first { it.ready }
            assertEquals(listOf("welcome", "appearance", "search"), empty.suggestions.map { it.id })
            assertTrue(!empty.nothingFound, "un champ vide n'annonce pas « rien trouvé »")

            viewModel.setQuery("bac")
            val found = viewModel.state.first { it.query == "bac" && it.sections.isNotEmpty() }
            assertEquals(SearchGroup.Help, found.sections.first().group)
            assertEquals(
                Route.HelpArticle("tank"),
                found.sections
                    .first()
                    .entries
                    .first()
                    .route,
            )

            viewModel.setQuery("zzzz")
            val nothing = viewModel.state.first { it.query == "zzzz" && it.sections.isEmpty() }
            assertTrue(nothing.nothingFound)
        }
}
