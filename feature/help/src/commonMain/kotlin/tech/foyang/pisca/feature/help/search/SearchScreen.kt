package tech.foyang.pisca.feature.help.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.input.rememberTyping
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.help.resources.Res
import tech.foyang.pisca.feature.help.resources.search_clear
import tech.foyang.pisca.feature.help.resources.search_field
import tech.foyang.pisca.feature.help.resources.search_group_actions
import tech.foyang.pisca.feature.help.resources.search_group_data
import tech.foyang.pisca.feature.help.resources.search_group_help
import tech.foyang.pisca.feature.help.resources.search_group_settings
import tech.foyang.pisca.feature.help.resources.search_nothing
import tech.foyang.pisca.feature.help.resources.search_nothing_hint
import tech.foyang.pisca.feature.help.resources.search_open_help
import tech.foyang.pisca.feature.help.resources.search_placeholder
import tech.foyang.pisca.feature.help.resources.search_results_spoken
import tech.foyang.pisca.feature.help.resources.search_suggestions
import tech.foyang.pisca.feature.help.resources.search_title

/**
 * La recherche unique (composants.md §9) : le champ est actif dès l'ouverture, les résultats se
 * remplacent sans animation, et la touche Entrée lance le premier.
 */
@Composable
public fun SearchScreen(
    viewModel: SearchViewModel,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchContent(state, viewModel::setQuery, onOpen, onBack, onHelp, modifier, focusField = true)
}

@Composable
internal fun SearchContent(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    focusField: Boolean = false,
) {
    val focus = remember { FocusRequester() }
    val typing = rememberTyping(state.query)
    val type: (String) -> Unit = {
        typing.type(it, it)
        onQueryChange(it)
    }
    if (focusField) LaunchedEffect(Unit) { focus.requestFocus() }
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.search_title), onBack = onBack, onHelp = onHelp)
        OutlinedTextField(
            value = typing.text,
            onValueChange = type,
            modifier =
                Modifier
                    .besideBar()
                    .widthIn(max = PiscaLayout.proseMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = PiscaLayout.marginCompact)
                    .padding(top = PiscaSpacing.space2)
                    .focusRequester(focus),
            label = { Text(stringResource(Res.string.search_field)) },
            placeholder = { Text(stringResource(Res.string.search_placeholder)) },
            leadingIcon = { Icon(PiscaIcons.Search, contentDescription = null) },
            trailingIcon = {
                if (typing.text.isNotEmpty()) {
                    IconButton(onClick = { type("") }) {
                        Icon(PiscaIcons.Close, contentDescription = stringResource(Res.string.search_clear))
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions =
                KeyboardActions(onSearch = {
                    state.sections
                        .firstOrNull()
                        ?.entries
                        ?.firstOrNull()
                        ?.let { onOpen(it.route) }
                }),
        )
        when {
            state.query.isBlank() -> Suggestions(state, onOpen)
            state.nothingFound -> NothingFound(state.query, onOpenHelp = { onOpen(Route.Help) })
            else -> Results(state, onOpen)
        }
    }
}

@Composable
private fun Suggestions(
    state: SearchUiState,
    onOpen: (Route) -> Unit,
) {
    LazyColumn(Modifier.besideBar().widthIn(max = PiscaLayout.proseMaxWidth), contentPadding = listPadding()) {
        item { GroupTitle(stringResource(Res.string.search_suggestions)) }
        item {
            RowGroup {
                state.suggestions.forEach { article ->
                    ListRow(
                        title = stringResource(article.title),
                        detail = stringResource(article.brief),
                        onClick = { onOpen(Route.HelpArticle(article.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Results(
    state: SearchUiState,
    onOpen: (Route) -> Unit,
) {
    LazyColumn(Modifier.besideBar().widthIn(max = PiscaLayout.proseMaxWidth), contentPadding = listPadding()) {
        item {
            // Région polie : TalkBack annonce le nombre de résultats à chaque frappe (composants.md §9).
            Text(
                pluralStringResource(Res.plurals.search_results_spoken, state.resultCount, state.resultCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = PiscaSpacing.space2).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        state.sections.forEach { section ->
            item(key = section.group) { GroupTitle(section.group.title()) }
            item {
                RowGroup {
                    section.entries.forEach { ListRow(title = it.title, detail = it.text, onClick = { onOpen(it.route) }) }
                }
            }
        }
    }
}

@Composable
private fun NothingFound(
    query: String,
    onOpenHelp: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .besideBar()
                .widthIn(max = PiscaLayout.proseMaxWidth)
                .fillMaxWidth()
                .padding(PiscaLayout.marginCompact),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        Text(stringResource(Res.string.search_nothing, query), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(Res.string.search_nothing_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onOpenHelp, modifier = Modifier.heightIn(min = PiscaLayout.touchTargetMin)) {
            Text(stringResource(Res.string.search_open_help))
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier
                .padding(top = PiscaSpacing.space4, bottom = PiscaSpacing.space1)
                .semantics { heading() },
    )
}

private fun listPadding(): PaddingValues =
    PaddingValues(
        horizontal = PiscaLayout.marginCompact,
        vertical = PiscaSpacing.space2,
    )

@Composable
private fun SearchGroup.title(): String =
    stringResource(
        when (this) {
            SearchGroup.Actions -> Res.string.search_group_actions
            SearchGroup.Settings -> Res.string.search_group_settings
            SearchGroup.Data -> Res.string.search_group_data
            SearchGroup.Help -> Res.string.search_group_help
        },
    )
