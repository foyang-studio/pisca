package tech.foyang.pisca.feature.help.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.core.ui.screen.besideBar
import tech.foyang.pisca.feature.help.HelpArticle
import tech.foyang.pisca.feature.help.HelpArticles
import tech.foyang.pisca.feature.help.HelpTopic
import tech.foyang.pisca.feature.help.resources.Res
import tech.foyang.pisca.feature.help.resources.help_screen_search
import tech.foyang.pisca.feature.help.resources.help_screen_title

/**
 * La rubrique Aide (CA-05.2, composants.md §11) : en tête, l'entrée de la recherche unique, puis les
 * articles par tâche, dans l'ordre des rubriques.
 */
@Composable
public fun HelpScreen(
    onOpen: (Route) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    articles: List<HelpArticle> = HelpArticles.all,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            stringResource(Res.string.help_screen_title),
            onBack = onBack,
            onSearch = { onOpen(Route.Search) },
            onHelp = { onOpen(Route.HelpArticle(HELP_ARTICLE)) },
        )
        LazyColumn(
            modifier = Modifier.besideBar().widthIn(max = PiscaLayout.proseMaxWidth),
            contentPadding = PaddingValues(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4),
        ) {
            item {
                OutlinedButton(
                    onClick = { onOpen(Route.Search) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin),
                ) {
                    Icon(PiscaIcons.Search, contentDescription = null)
                    Text(stringResource(Res.string.help_screen_search), modifier = Modifier.padding(start = PiscaSpacing.space2))
                }
            }
            HelpTopic.entries.forEach { topic ->
                val inTopic = articles.filter { it.topic == topic }
                if (inTopic.isNotEmpty()) {
                    item(key = topic) {
                        Text(
                            stringResource(topic.title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = PiscaSpacing.space6, bottom = PiscaSpacing.space1).semantics { heading() },
                        )
                    }
                    item {
                        RowGroup {
                            inTopic.forEach { article ->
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
        }
    }
}

/** L'article qui explique l'Aide elle-même. */
internal const val HELP_ARTICLE: String = "help"
