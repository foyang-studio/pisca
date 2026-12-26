package tech.foyang.pisca.core.packs

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** Le catalogue de l'accueil sur les packs réellement embarqués. */
class PackWelcomeCatalogTest {
    private val catalog = PackWelcomeCatalog()

    @Test
    fun `le Cameroun regle la devise, la langue et le fuseau (CA-01_2)`() =
        runTest {
            assertEquals(listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS")), catalog.countries())
        }

    @Test
    fun `le Clarias est propose, avec ses noms, et n'est pas provisoire`() =
        runTest {
            val clarias = catalog.species().single()
            assertEquals("clarias-gariepinus", clarias.id)
            assertEquals("Silure africain (Clarias)", clarias.names["fr"])
            assertFalse(clarias.provisional)
        }
}
