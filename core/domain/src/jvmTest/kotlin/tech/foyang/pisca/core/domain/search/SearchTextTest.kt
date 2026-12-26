package tech.foyang.pisca.core.domain.search

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchTextTest {
    @Test
    fun `les accents et la casse sont retirés`() {
        assertEquals("reglages depense oeuf", SearchText.normalize("Réglages Dépense Œuf"))
        assertEquals(listOf("aujourd", "hui"), SearchText.words("Aujourd’hui"))
    }

    @Test
    fun `les lettres des noms camerounais sont repliées`() {
        assertEquals("ngo", SearchText.normalize("Ŋgɔ"))
        assertEquals("mbe", SearchText.normalize("Mbɛ"))
    }

    @Test
    fun `un diacritique deja decompose est retire`() {
        assertEquals("depense", SearchText.normalize("de\u0301pense"))
    }

    @Test
    fun `la ponctuation separe les mots`() {
        assertEquals(listOf("taille", "du", "texte", "130"), SearchText.words("« Taille du texte » : 130 %"))
    }

    @Test
    fun `distance d'edition au plus un`() {
        assertTrue(SearchText.withinOneEdit("coleurs", "couleurs"))
        assertTrue(SearchText.withinOneEdit("couleur", "couleurs"))
        assertTrue(SearchText.withinOneEdit("coulejrs", "couleurs"))
        assertTrue(SearchText.withinOneEdit("police", "police"))
        assertFalse(SearchText.withinOneEdit("colers", "couleurs"))
        assertFalse(SearchText.withinOneEdit("ab", "ba"))
        assertFalse(SearchText.withinOneEdit("abcd", "badc"))
    }
}
