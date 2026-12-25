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
     * La lecture TalkBack : « 235 grammes », « 1,24 kilogramme », « 2 kilogrammes ». Les chiffres, sans
     * séparateur de milliers, sont dits en toutes lettres par la synthèse vocale. En français, le pluriel
     * commence à 2.
     */
    public fun spoken(
        grams: Long,
        notation: WeightNotation,
    ): String {
        if (isGrams(grams)) {
            val name = if (grams.magnitude() < PLURAL_FROM) notation.gramOne else notation.gramMany
            return PiscaNumbers.spoken(grams, decimals = 0) + " " + name
        }
        val name = if (grams.magnitude() < PLURAL_FROM * GRAMS_PER_KILOGRAM) notation.kilogramOne else notation.kilogramMany
        return kilograms(grams, PiscaNumbers.DECIMAL_SEPARATOR, grouped = false) + " " + name
    }

    private fun isGrams(grams: Long): Boolean = grams.magnitude() < GRAMS_PER_KILOGRAM

    /** Le poids en kilos, arrondi au centième le plus proche (moitié vers le haut), sans zéro final. */
    private fun kilograms(
        grams: Long,
        separator: Char,
        grouped: Boolean = true,
    ): String {
        val centi = (grams.magnitude() + HALF_CENTI) / GRAMS_PER_CENTI
        val text = if (grouped) PiscaNumbers.decimal(centi, CENTI_DECIMALS) else PiscaNumbers.spoken(centi, CENTI_DECIMALS)
        val trimmed = text.trimEnd('0').trimEnd(separator)
        return if (grams < 0) PiscaNumbers.MINUS + trimmed else trimmed
    }

    private fun Long.magnitude(): Long = if (this < 0) -this else this

    private const val GRAMS_PER_KILOGRAM = 1_000L
    private const val GRAMS_PER_CENTI = 10L
    private const val HALF_CENTI = 5L
    private const val CENTI_DECIMALS = 2
    private const val PLURAL_FROM = 2L
}
