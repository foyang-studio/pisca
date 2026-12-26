package tech.foyang.pisca.core.domain.search

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.model.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SearchIndexTest {
    private fun entry(
        id: String,
        group: SearchGroup,
        title: String,
        keywords: String = "",
        text: String = "",
    ) = SearchEntry(id, group, title, keywords, text, Route.Today)

    private val couleurs = entry("couleurs", SearchGroup.Settings, "Couleurs", "palette couleur dynamique colors theme", "Eau profonde")
    private val theme = entry("theme", SearchGroup.Settings, "Thème clair ou sombre", "sombre nuit dark light mode")
    private val taille = entry("taille", SearchGroup.Settings, "Taille du texte", "grand petit agrandir lire text size zoom")
    private val police = entry("police", SearchGroup.Settings, "Police", "typographie lettres font typeface")
    private val nourri = entry("nourri", SearchGroup.Actions, "Nourri", "repas feed aliment")
    private val aideCouleurs = entry("aide-couleurs", SearchGroup.Help, "Changer les couleurs", "palette", "Choisis une palette")
    private val index = SearchIndex(listOf(couleurs, theme, taille, police, nourri, aideCouleurs))

    private fun ids(query: String) = index.search(query).associate { section -> section.group to section.entries.map { it.id } }

    @Test
    fun `une faute de frappe est pardonnee a partir de quatre lettres`() {
        assertEquals(listOf("couleurs"), ids("coleurs")[SearchGroup.Settings])
        assertEquals(emptyMap(), ids("plc"))
    }

    @Test
    fun `les accents et la casse sont ignores`() {
        assertEquals(listOf("theme", "couleurs"), ids("THEME")[SearchGroup.Settings])
        assertEquals(listOf("theme", "couleurs"), ids("thème")[SearchGroup.Settings])
    }

    /**
     * La preuve qui ne dépend pas de la tolérance : deux accents font deux écarts, et la tolérance n'en
     * pardonne qu'un ; un mot de trois lettres n'a aucune tolérance. Seul le repli des accents les trouve.
     */
    @Test
    fun `deux accents ou un mot court se trouvent sans accent`() {
        val eleve = entry("eleve", SearchGroup.Data, "Poids élevé")
        val ete = entry("ete", SearchGroup.Data, "Bac d’été")
        val accents = SearchIndex(listOf(eleve, ete))
        assertEquals(
            listOf("eleve"),
            accents
                .search("eleve")
                .single()
                .entries
                .map { it.id },
        )
        assertEquals(
            listOf("ete"),
            accents
                .search("ete")
                .single()
                .entries
                .map { it.id },
        )
    }

    @Test
    fun `les mots-cles anglais trouvent leur reglage`() {
        assertEquals(listOf("police"), ids("font")[SearchGroup.Settings])
        assertEquals(listOf("taille"), ids("text size")[SearchGroup.Settings])
    }

    @Test
    fun `tous les termes doivent correspondre`() {
        assertEquals(listOf("taille"), ids("grand texte")[SearchGroup.Settings])
        assertEquals(emptyMap(), ids("grand palette"))
    }

    @Test
    fun `les groupes suivent l'ordre Actions, Reglages, Donnees, Aide`() {
        val groups = index.search("palette").map { it.group }
        assertEquals(listOf(SearchGroup.Settings, SearchGroup.Help), groups)
        val all = SearchIndex(listOf(aideCouleurs, couleurs, nourri.copy(keywords = "couleurs"))).search("couleurs").map { it.group }
        assertEquals(listOf(SearchGroup.Actions, SearchGroup.Settings, SearchGroup.Help), all)
    }

    @Test
    fun `le titre l'emporte sur les mots-cles, un debut de mot sur un mot proche`() {
        val titre = entry("titre", SearchGroup.Settings, "Palette")
        val motCle = entry("mot-cle", SearchGroup.Settings, "Autre", keywords = "palette")
        val texte = entry("texte", SearchGroup.Settings, "Encore", text = "palette")
        val proche = entry("proche", SearchGroup.Settings, "Palettes")
        val ranked =
            SearchIndex(listOf(texte, motCle, proche, titre))
                .search("palette")
                .single()
                .entries
                .map { it.id }
        assertEquals(listOf("proche", "titre", "mot-cle", "texte"), ranked)
        val fuzzy = SearchIndex(listOf(entry("a", SearchGroup.Settings, "Palxtte"), entry("b", SearchGroup.Settings, "Autre", "palettes")))
        assertEquals(
            listOf("b", "a"),
            fuzzy
                .search("palette")
                .single()
                .entries
                .map { it.id },
        )
    }

    @Test
    fun `au plus cinq resultats par groupe`() {
        val many = (1..8).map { entry("r$it", SearchGroup.Settings, "Rappel $it") }
        val section = SearchIndex(many).search("rappel").single()
        assertEquals((1..5).map { "r$it" }, section.entries.map { it.id })
    }

    @Test
    fun `une requete vide ne rend rien`() {
        assertTrue(index.search("").isEmpty())
        assertTrue(index.search("  « »  ").isEmpty())
    }

    @Test
    fun `un identifiant en double est refuse`() {
        val error = assertFailsWith<IllegalArgumentException> { SearchIndex(listOf(couleurs, couleurs.copy(title = "Autre"))) }
        assertTrue("couleurs" in error.message.orEmpty())
    }

    @Test
    fun `le moteur fusionne les donnees, filtrees par la meme regle`() =
        runTest {
            val bacA = entry("bac-a", SearchGroup.Data, "Bac A", "bache")
            val bacB = entry("bac-b", SearchGroup.Data, "Bac B, béton")
            var asked: List<String>? = null
            val source =
                DataSearchSource { tokens, limit ->
                    asked = tokens
                    assertEquals(SearchEngine.DATA_CANDIDATES, limit)
                    listOf(bacA, bacB)
                }
            val engine = SearchEngine(SearchIndex.build(listOf(SearchContributor { listOf(nourri) })), listOf(source))
            val sections = engine.search("béton")
            assertEquals(listOf("beton"), asked)
            assertEquals(listOf(SearchSection(SearchGroup.Data, listOf(bacB))), sections)
            assertTrue(engine.search(" ").isEmpty())
        }
}
