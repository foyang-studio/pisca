package tech.foyang.pisca.core.ui.money

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.MoneyFigure
import tech.foyang.pisca.core.designsystem.components.MoneyStyle
import tech.foyang.pisca.core.designsystem.components.MoneyTone
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.format.MoneyFormatter
import tech.foyang.pisca.core.ui.format.MoneyNotation
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.currency_xaf_spoken
import tech.foyang.pisca.core.ui.resources.currency_xaf_symbol
import tech.foyang.pisca.core.ui.resources.money_spoken
import tech.foyang.pisca.core.ui.resources.money_spoken_negative

/**
 * L'écriture d'une devise. Seul le franc CFA est connu en M1 ; le pack pays (M2) apportera les autres. Une
 * devise inconnue est refusée : écrite au hasard (deux décimales ?), elle mentirait sur le montant.
 */
@Composable
public fun rememberMoneyNotation(currency: CurrencyCode): MoneyNotation {
    require(currency == CurrencyCode.XAF) { "devise sans notation avant le pack pays : ${currency.code}" }
    return MoneyNotation(
        stringResource(Res.string.currency_xaf_symbol),
        minorUnits = 0,
        spokenName = stringResource(Res.string.currency_xaf_spoken),
    )
}

/**
 * La lecture TalkBack d'un montant : « 194000 francs CFA », « moins 12300 francs CFA ». Les chiffres, sans
 * séparateur, sont dits en toutes lettres par la synthèse vocale, dans la langue de sa voix.
 */
@Composable
public fun spokenMoney(money: Money): String {
    val notation = rememberMoneyNotation(money.currency)
    val digits = MoneyFormatter.spokenDigits(money, notation)
    val template = if (money.isNegative) Res.string.money_spoken_negative else Res.string.money_spoken
    return stringResource(template, digits, notation.spokenName)
}

/** Un montant écrit dans sa devise ; [showSign] écrit aussi le « + » d'un montant positif. */
@Composable
public fun formattedMoney(
    money: Money,
    showSign: Boolean = false,
): String = MoneyFormatter.format(money, rememberMoneyNotation(money.currency), showSign)

/**
 * Un montant du métier (composants.md §1) : écrit par le formateur, lu par TalkBack. [change], s'il est
 * donné, passe dans la puce éphémère sous le montant, toujours signé.
 *
 * @param showSign écrit le « + » d'un montant positif : un écart, une variation.
 */
@Composable
public fun MoneyText(
    money: Money,
    modifier: Modifier = Modifier,
    style: MoneyStyle = MoneyStyle.Medium,
    tone: MoneyTone = MoneyTone.Neutral,
    showSign: Boolean = false,
    change: Money? = null,
) {
    MoneyFigure(
        text = formattedMoney(money, showSign),
        spokenText = spokenMoney(money),
        modifier = modifier,
        style = style,
        tone = tone,
        change = change?.let { formattedMoney(it, showSign = true) },
        changeSpokenText = change?.let { spokenMoney(it) },
    )
}
