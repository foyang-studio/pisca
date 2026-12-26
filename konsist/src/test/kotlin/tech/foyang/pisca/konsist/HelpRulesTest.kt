package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * La garde de l'aide (CA-05.3, tests.md §2.2) : tout écran et tout réglage livrés sont cités par un
 * article du registre `HelpArticles`. Elle lit le code, pas le texte des articles.
 */
class HelpRulesTest {
    private val production = Konsist.scopeFromProduction()
    private val registry = production.files.single { it.name == "HelpArticles" && it.path.replace(BACKSLASH, "/").contains("/feature/help/") }

    @Test
    fun `chaque ecran a son article d'aide`() {
        val routes =
            (production.objects().filter { it.parentInterfaces().any { p -> p.name == "Route" } }.map { it.name }) +
                production.classes().filter { it.parentInterfaces().any { p -> p.name == "Route" } }.map { it.name }
        val missing = routes.filterNot { registry.text.contains("Route.$it::class") }
        assertTrue(missing.isEmpty(), "Écrans sans article d'aide (CA-05.3) : $missing")
    }

    @Test
    fun `chaque reglage a son article d'aide`() {
        val settings = production.classes().single { it.name == "SettingKey" }.enumConstants.map { it.name }
        val missing = settings.filterNot { registry.text.contains("SettingKey.$it") }
        assertTrue(missing.isEmpty(), "Réglages sans article d'aide (CA-05.3) : $missing")
    }
}

private const val BACKSLASH = "\\"
