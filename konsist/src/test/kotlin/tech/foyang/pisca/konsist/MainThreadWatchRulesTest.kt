package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tout test Robolectric de l'app crée `PiscaApplication`, qui surveille le fil principal en débogage. Robolectric garde ce fil
 * d'un test à l'autre : sans remise à zéro, l'app du test suivant s'arrête au démarrage, loin du test fautif.
 */
class MainThreadWatchRulesTest {
    @Test
    fun `un test qui lance l'app retire ensuite la surveillance du fil principal`() {
        val tests = Konsist.scopeFromTest().files.filter { LAUNCHES_APP.containsMatchIn(it.text) && it.moduleName == APP }
        assertTrue(tests.isNotEmpty(), "aucun test de l'app trouvé : la garde ne lit plus rien")
        val missing =
            tests.filterNot { file ->
                val rules = RULE.findAll(file.text).count()
                // Avec une autre règle, celle-ci l'entoure : l'app se ferme avant la remise à zéro.
                if (rules > 1) OUTER_RESET.containsMatchIn(file.text) else RESET.containsMatchIn(file.text)
            }
        assertEquals(emptyList(), missing.map { it.name }, "tests sans MainThreadWatchReset, ou sans order = 0 à côté d'une autre règle")
    }

    private companion object {
        const val APP = "androidApp"
        val LAUNCHES_APP = Regex("""@RunWith\(RobolectricTestRunner|\bMainActivity\b""")
        val RULE = Regex("""@get:Rule\b""")
        val RESET = Regex("""@get:Rule(\(order = 0\))?\s+val \w+ = MainThreadWatchReset\(\)""")
        val OUTER_RESET = Regex("""@get:Rule\(order = 0\)\s+val \w+ = MainThreadWatchReset\(\)""")
    }
}
