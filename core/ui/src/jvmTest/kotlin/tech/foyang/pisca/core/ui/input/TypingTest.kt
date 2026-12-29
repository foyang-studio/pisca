package tech.foyang.pisca.core.ui.input

import kotlin.test.Test
import kotlin.test.assertEquals

/** La frappe fait foi : une valeur qui revient en retard ne reprend pas les lettres tapées depuis. */
class TypingTest {
    private val typing = Typing("", "") { it }

    private fun type(vararg texts: String) = texts.forEach { typing.type(it, it) }

    @Test
    fun `les valeurs qui reviennent en retard n'effacent rien`() {
        type("F", "Fe", "Fer")
        for (late in listOf("F", "Fe", "Fer")) {
            typing.receive(late)
            assertEquals("Fer", typing.text)
        }
    }

    @Test
    fun `l'app peut sauter des valeurs`() {
        type("a", "ab", "abc")
        typing.receive("ab")
        type("abcd")
        typing.receive("abcd")
        assertEquals("abcd", typing.text)
    }

    @Test
    fun `une valeur venue d'ailleurs remplace la saisie, meme deja ecrite avant`() {
        type("a", "ab", "a")
        typing.receive("a")
        typing.receive("ab")
        assertEquals("ab", typing.text)
        typing.receive("Bac 2")
        assertEquals("Bac 2", typing.text)
    }

    @Test
    fun `un zero ecrit reste ecrit, et vaut autant qu'un champ vide`() {
        val number = Typing("", 0) { if (it == 0) "" else "$it" }
        number.type("0", 0)
        number.receive(0)
        assertEquals("0", number.text)
        number.type("08", 8)
        number.receive(8)
        assertEquals("08", number.text)
        number.receive(120)
        assertEquals("120", number.text)
    }
}
