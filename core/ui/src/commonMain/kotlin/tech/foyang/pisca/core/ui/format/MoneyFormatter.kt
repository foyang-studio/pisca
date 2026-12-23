package tech.foyang.pisca.core.ui.format

import tech.foyang.pisca.core.model.Money

/**
 * Un montant écrit (« 194 000 F », « −12 300 F ») et sa lecture (« moins 12300 francs CFA »).
 *
 * Le nombre ne se coupe jamais : ses groupes sont liés par des espaces fines insécables. La seule coupure
 * permise est entre le nombre et la devise ([CURRENCY_BREAK]) : trop étroit, « 194 000 » puis « F » à la
 * ligne (composants.md §1). C'est le formateur qui la pose, pas le composant.
 */
public object MoneyFormatter {
    /** L'espace sécable entre le nombre et la devise : le seul endroit où un montant peut passer à la ligne. */
    public const val CURRENCY_BREAK: Char = ' '

    /**
     * @param showSign écrit aussi le signe d'un montant positif (« +48 500 F ») : une variation, un écart.
     *   Un montant négatif porte toujours le sien ; zéro n'en porte jamais.
     */
    public fun format(
        money: Money,
        notation: MoneyNotation,
        showSign: Boolean = false,
    ): String {
        val sign = if (showSign && money.minor > 0) PiscaNumbers.PLUS.toString() else ""
        return sign + PiscaNumbers.decimal(money.minor, notation.minorUnits) + CURRENCY_BREAK + notation.symbol
    }

    /** Les chiffres seuls de la valeur absolue ; le signe est dit par le gabarit de lecture. */
    public fun spokenDigits(
        money: Money,
        notation: MoneyNotation,
    ): String = PiscaNumbers.spoken(money.minor, notation.minorUnits)
}
