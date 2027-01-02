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
            // Litres par mètre cube : conversion d'unité (StockingDesk).
            "const val LITERS_PER_M3 = 1_000.0",
            // Milieu de deux valeurs : constante mathématique (Interpolation.kt).
            "): Double = (a + b) / 2",
            // Deux demi-boîtes par boîte, et le demi de l'arrondi « demi vers le haut » : règle d'arrondi (RationRounding).
            "private const val HALVES_PER_BOX = 2",
            "private const val HALF_UP = 0.5",
            // Centimètres cubes par litre : conversion d'unité (TankRules).
            "private const val CM3_PER_LITER = 1_000.0",
            // L'aire d'un disque depuis son diamètre, π·d²/4 : constante mathématique (TankRules).
            "private const val QUARTER = 4.0",
        )

    /**
     * Borne de saisie ou de recherche fixée par la spec : une constante nommée par ligne, avec sa source. Une valeur
     * zootechnique, fiscale ou tarifaire n'entre jamais ici (Coordination, 2026-12-26).
     */
    private val SPEC_BOUNDS =
        setOf(
            // CA-02.4 : un volume de plus de 1 000 m³ est refusé (TankRules).
            "public const val MAX_VOLUME_LITERS: Long = 1_000_000",
            // ADR-013 §2 : la tolérance aux fautes porte sur les 50 premiers candidats (SearchEngine).
            "public const val DATA_CANDIDATES: Int = 50",
            // ADR-013 §3 : au plus cinq résultats par groupe (SearchIndex).
            "public const val MAX_PER_GROUP: Int = 5",
            // composants.md §9 : une faute n'est pardonnée qu'à partir de quatre lettres (SearchIndex).
            "public const val MIN_FUZZY_LENGTH: Int = 4",
            // CA-01.1 : le nom de la ferme tient en 60 caractères au plus (FarmRules).
            "public const val MAX_NAME_LENGTH: Int = 60",
        )

    private val ALLOWED = Regex("""(0|1|100)(\.0)?[LfF]?""")
    private val NUMBER = Regex("""(?<![\w.])\d[\d_]*(\.\d+)?([eE][+-]?\d+)?[LfF]?(?![\w.])""")
    private val COMMENT = Regex("""//[^\n]*|/\*[\s\S]*?\*/""")
    private val STRING = Regex(""""(\\.|[^"\\])*"""")

    fun of(text: String): List<String> =
        text.lines()
            .filterNot { line -> line.trim().let { it in WHITELIST || it in SPEC_BOUNDS } }
            .joinToString("\n")
            .replace(COMMENT, " ")
            .replace(STRING, " ")
            .let { code -> NUMBER.findAll(code).map { it.value }.filterNot { ALLOWED.matches(it) }.toList() }
}
