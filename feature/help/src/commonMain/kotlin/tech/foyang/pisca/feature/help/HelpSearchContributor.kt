package tech.foyang.pisca.feature.help

import org.jetbrains.compose.resources.getString
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.search.SearchEntry
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.model.Route

/**
 * Les articles d'aide dans la recherche unique (groupe Aide). Les textes sont lus dans la langue
 * courante des ressources. [open] dit quelle route ouvre un article : la route de l'Aide arrive avec
 * son écran ; d'ici là, l'appelant la fournit.
 */
public class HelpSearchContributor(
    private val open: (HelpArticle) -> Route,
    private val articles: List<HelpArticle> = HelpArticles.all,
) : SearchContributor {
    override suspend fun entries(): List<SearchEntry> =
        articles.map { article ->
            SearchEntry(
                id = "$ID_PREFIX${article.id}",
                group = SearchGroup.Help,
                title = getString(article.title),
                keywords = getString(article.keywords),
                text = getString(article.brief),
                route = open(article),
            )
        }

    public companion object {
        /** Préfixe des identifiants de recherche des articles, pour qu'ils ne heurtent aucun réglage. */
        public const val ID_PREFIX: String = "help:"
    }
}
