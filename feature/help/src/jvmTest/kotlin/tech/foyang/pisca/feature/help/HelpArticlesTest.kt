package tech.foyang.pisca.feature.help

import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString
import tech.foyang.pisca.core.domain.search.SearchGroup
import tech.foyang.pisca.core.domain.search.SearchIndex
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Second test de la garde de l'aide (tests.md §2.2) : les renvois et les textes des articles. */
class HelpArticlesTest {
    private val articles = HelpArticles.all

    @Test
    fun `les identifiants sont uniques`() {
        assertEquals(articles.size, articles.map { it.id }.toSet().size)
    }

    @Test
    fun `chaque renvoi designe un article qui existe, un a trois par article`() {
        val ids = articles.map { it.id }.toSet()
        articles.forEach { article ->
            assertTrue(article.seeAlso.size in 1..MAX_SEE_ALSO, "${article.id} : ${article.seeAlso.size} renvois")
            val dead = article.seeAlso.filterNot { it in ids || it == article.id }
            assertTrue(dead.isEmpty(), "${article.id} renvoie à des articles absents : $dead")
            assertTrue(article.id !in article.seeAlso, "${article.id} se cite lui-même")
        }
    }

    @Test
    fun `chaque article cite au moins un ecran (tests_md 2_2)`() {
        val orphans = articles.filter { it.screens.isEmpty() }.map { it.id }
        assertTrue(orphans.isEmpty(), "Articles sans écran : $orphans")
    }

    @Test
    fun `l'ecran de l'accueil ouvre son article, pas celui des bacs`() {
        assertEquals("welcome", HelpArticles.articleFor(Route.Welcome)?.id)
        assertEquals("appearance", HelpArticles.articleFor(Route.Appearance())?.id)
        assertEquals("farm", HelpArticles.articleFor(Route.Settings)?.id)
        assertEquals("tanks", HelpArticles.articleFor(Route.TankDetail(TankId.new()))?.id)
        assertEquals("search", HelpArticles.articleFor(Route.Search)?.id)
        assertEquals("help", HelpArticles.articleFor(Route.HelpArticle("tank"))?.id)
    }

    @Test
    fun `deux a quatre etapes par article`() {
        articles.forEach { assertTrue(it.steps.size in MIN_STEPS..MAX_STEPS, "${it.id} : ${it.steps.size} étapes") }
    }

    @Test
    fun `chaque texte existe en francais et n'est pas vide`() =
        runTest {
            articles.forEach { article ->
                val texts = listOf(article.title, article.keywords, article.brief) + article.steps + listOfNotNull(article.tip)
                texts.forEach { assertTrue(getString(it).isNotBlank(), "${article.id} : texte vide (${it.key})") }
            }
            HelpTopic.entries.forEach { assertTrue(getString(it.title).isNotBlank()) }
        }

    @Test
    fun `l'ecran et le reglage trouvent leur article`() {
        assertEquals("today", HelpArticles.articleFor(Route.Today)?.id)
        SettingKey.entries.forEach { key ->
            val expected = if (key.route() is Route.Appearance) "appearance" else "farm"
            assertEquals(expected, HelpArticles.articleFor(key)?.id)
        }
    }

    @Test
    fun `les articles entrent dans la recherche, groupe Aide`() =
        runTest {
            val index = SearchIndex.build(listOf(HelpSearchContributor(open = { Route.Today })))
            assertEquals(articles.size, index.size)
            val font = index.search("font").single()
            assertEquals(SearchGroup.Help, font.group)
            // « font » est un mot-clé de l’apparence, et le début de « fonction » dans le texte de la recherche.
            assertEquals(listOf("help:appearance", "help:search"), font.entries.map { it.id })
            assertEquals(
                "help:box",
                index
                    .search("boite")
                    .single()
                    .entries
                    .first()
                    .id,
            )
        }

    private companion object {
        const val MAX_SEE_ALSO = 3
        const val MIN_STEPS = 2
        const val MAX_STEPS = 4
    }
}
