package tech.foyang.pisca.konsist

/**
 * Les littéraux numériques d'un fichier de core:domain, hors commentaires, chaînes, 0, 1, 100 et liste blanche (R10,
 * tests.md) : toute autre valeur vient d'un pack.
 */
object EngineLiterals {
    /**
     * Liste blanche commentée : conversions d'unité et constantes mathématiques, jamais une valeur zootechnique,
     * fiscale ou tarifaire. Chaque entrée est une ligne entière du code.
     */
    private val WHITELIST =
        setOf(
            // Grammes par kilogramme : conversion d'unité (DensityCalculator).
            "const val GRAMS_PER_KG = 1_000.0",
            // Milieu de deux valeurs : constante mathématique (Interpolation.kt).
            "): Double = (a + b) / 2",
            // Deux demi-boîtes par boîte, et le demi de l'arrondi « demi vers le haut » : règle d'arrondi (RationRounding).
            "private const val HALVES_PER_BOX = 2",
            "private const val HALF_UP = 0.5",
        )

    private val ALLOWED = Regex("""(0|1|100)(\.0)?[LfF]?""")
    private val NUMBER = Regex("""(?<![\w.])\d[\d_]*(\.\d+)?([eE][+-]?\d+)?[LfF]?(?![\w.])""")
    private val COMMENT = Regex("""//[^\n]*|/\*[\s\S]*?\*/""")
    private val STRING = Regex(""""(\\.|[^"\\])*"""")

    fun of(text: String): List<String> =
        text.lines()
            .filterNot { line -> line.trim() in WHITELIST }
            .joinToString("\n")
            .replace(COMMENT, " ")
            .replace(STRING, " ")
            .let { code -> NUMBER.findAll(code).map { it.value }.filterNot { ALLOWED.matches(it) }.toList() }
}
