package tech.foyang.pisca.core.ui.format

import tech.foyang.pisca.core.model.Money

/**
 * Comment une devise s'écrit : son symbole et son nombre de décimales. Le pack pays les fournit ; le franc
 * CFA s'écrit « F », sans décimale.
 */
public class MoneyNotation(
    public val symbol: String,
    public val minorUnits: Int,
    public val spokenName: String,
)

/** Un montant écrit (« 194 000 F », « −12 300 F ») et sa lecture (« moins 12300 francs CFA »). */
public object MoneyFormatter {
    public fun format(
        money: Money,
        notation: MoneyNotation,
    ): String = PiscaNumbers.decimal(money.minor, notation.minorUnits) + PiscaNumbers.NO_BREAK_SPACE + notation.symbol

    /** Les chiffres seuls de la valeur absolue ; le signe est dit par le gabarit de lecture. */
    public fun spokenDigits(
        money: Money,
        notation: MoneyNotation,
    ): String = PiscaNumbers.spoken(money.minor, notation.minorUnits)
}
