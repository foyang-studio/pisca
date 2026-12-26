package tech.foyang.pisca.core.ui.format

/**
 * L'écriture d'un poids de poisson (composants.md §13) : en grammes sous le kilo (« 235 g »), en kilos au-delà,
 * à deux décimales au plus, sans zéro final (« 1,24 kg », « 1,5 kg », « 2 kg »). Le poids reste un entier de
 * grammes jusqu'ici ; seul l'affichage arrondit, au centième de kilo le plus proche.
 */
public object WeightFormatter {
    /** 235 → « 235 g » ; 1 240 → « 1,24 kg » ; 1 500 → « 1,5 kg ». L'unité ne se sépare pas du nombre. */
    public fun format(
        grams: Long,
        notation: WeightNotation,
    ): String =
        if (isGrams(grams)) {
            PiscaNumbers.group(grams) + PiscaNumbers.NO_BREAK_SPACE + notation.gramSymbol
        } else {
            kilograms(grams, PiscaNumbers.DECIMAL_SEPARATOR) + PiscaNumbers.NO_BREAK_SPACE + notation.kilogramSymbol
        }

    /**
     * La lecture TalkBack : « 235 grammes », « 1,24 kilogramme », « 2 kilogrammes », « moins 12 grammes ». Les
     * chiffres, sans séparateur de milliers, sont dits en toutes lettres par la synthèse vocale ; le signe est
     * dit par un mot, au-dessus comme au-dessous du kilo, car la synthèse ne lit pas toujours « − ». En
     * français, le pluriel commence à 2 : il se décide sur le nombre lu, donc après l'arrondi (1 995 g se lit
     * « 2 kilogrammes »).
     */
    public fun spoken(
        grams: Long,
        notation: WeightNotation,
    ): String {
        val sign = if (grams < 0) notation.minusWord + " " else ""
        if (isGrams(grams)) {
            val name = if (grams.magnitude() < PLURAL_FROM) notation.gram.one else notation.gram.many
            return sign + PiscaNumbers.spoken(grams, decimals = 0) + " " + name
        }
        val centi = centikilograms(grams)
        val name = if (centi < PLURAL_FROM * CENTI_PER_KILOGRAM) notation.kilogram.one else notation.kilogram.many
        return sign + trimmed(PiscaNumbers.spoken(centi, CENTI_DECIMALS)) + " " + name
    }

    private fun isGrams(grams: Long): Boolean = grams.magnitude() < GRAMS_PER_KILOGRAM

    /** Le poids écrit en kilos, arrondi au centième le plus proche (moitié vers le haut), sans zéro final. */
    private fun kilograms(
        grams: Long,
        separator: Char,
    ): String {
        val text = trimmed(PiscaNumbers.decimal(centikilograms(grams), CENTI_DECIMALS), separator)
        return if (grams < 0) PiscaNumbers.MINUS + text else text
    }

    /** La valeur absolue en centièmes de kilo, arrondie au plus proche, la moitié vers le haut. */
    private fun centikilograms(grams: Long): Long = (grams.magnitude() + HALF_CENTI) / GRAMS_PER_CENTI

    private fun trimmed(
        text: String,
        separator: Char = PiscaNumbers.DECIMAL_SEPARATOR,
    ): String = text.trimEnd('0').trimEnd(separator)

    private fun Long.magnitude(): Long = if (this < 0) -this else this

    private const val GRAMS_PER_KILOGRAM = 1_000L
    private const val GRAMS_PER_CENTI = 10L
    private const val CENTI_PER_KILOGRAM = 100L
    private const val HALF_CENTI = 5L
    private const val CENTI_DECIMALS = 2
    private const val PLURAL_FROM = 2L
}
