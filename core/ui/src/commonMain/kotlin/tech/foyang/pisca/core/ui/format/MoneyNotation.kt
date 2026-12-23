package tech.foyang.pisca.core.ui.format

/**
 * Comment une devise s'écrit : son symbole et son nombre de décimales. Le pack pays les fournit ; le franc
 * CFA s'écrit « F », sans décimale.
 */
public class MoneyNotation(
    public val symbol: String,
    public val minorUnits: Int,
    public val spokenName: String,
)
