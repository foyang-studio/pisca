package tech.foyang.pisca.konsist

import kotlin.test.Test
import kotlin.test.assertEquals

/** La garde de R10 elle-même : elle voit les valeurs en dur, et rien d'autre. */
class EngineLiteralsTest {
    @Test
    fun `une valeur zootechnique en dur est vue, 0, 1 et 100 non`() {
        val code =
            """
            val k = 0.75
            val pct = 3.5 / 100
            val n = 1L + 0 + 1.0 + 1_000
            val e = 1e-9
            """.trimIndent()
        assertEquals(listOf("0.75", "3.5", "1_000", "1e-9"), EngineLiterals.of(code))
    }

    @Test
    fun `commentaires, chaînes, identifiants et liste blanche sont ignorés`() {
        val code =
            """
            // 0,0005 par jour
            /* 28 °C */
            require(x > 0) { "poids 2 kg" }
            val g2 = x.toInt()
            const val GRAMS_PER_KG = 1_000.0
            """.trimIndent()
        assertEquals(emptyList(), EngineLiterals.of(code))
    }
}
