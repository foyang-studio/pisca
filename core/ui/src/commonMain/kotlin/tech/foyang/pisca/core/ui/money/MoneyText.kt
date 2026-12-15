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
 * L'écriture d'une devise. Seul le franc CFA est connu en M1 ; une autre devise s'écrit par son code ISO,
 * à deux décimales (le défaut de l'ISO 4217), en attendant le pack pays (M2).
 */
@Composable
public fun rememberMoneyNotation(currency: CurrencyCode): MoneyNotation =
    if (currency == CurrencyCode.XAF) {
        MoneyNotation(
            stringResource(Res.string.currency_xaf_symbol),
            minorUnits = 0,
            spokenName = stringResource(Res.string.currency_xaf_spoken),
        )
    } else {
        MoneyNotation(currency.code, minorUnits = DEFAULT_MINOR_UNITS, spokenName = currency.code)
    }

/** La lecture TalkBack d'un montant : « 194000 francs CFA », « moins 12300 francs CFA ». */
@Composable
public fun spokenMoney(money: Money): String {
    val notation = rememberMoneyNotation(money.currency)
    val digits = MoneyFormatter.spokenDigits(money, notation)
    val template = if (money.isNegative) Res.string.money_spoken_negative else Res.string.money_spoken
    return stringResource(template, digits, notation.spokenName)
}

/** Un montant écrit dans sa devise. */
@Composable
public fun formattedMoney(money: Money): String = MoneyFormatter.format(money, rememberMoneyNotation(money.currency))

/**
 * Un montant du métier (composants.md §1) : écrit par le formateur, lu par TalkBack en toutes lettres.
 * [change], s'il est donné, passe dans la puce éphémère sous le montant.
 */
@Composable
public fun MoneyText(
    money: Money,
    modifier: Modifier = Modifier,
    style: MoneyStyle = MoneyStyle.Medium,
    tone: MoneyTone = MoneyTone.Neutral,
    change: Money? = null,
) {
    MoneyFigure(
        text = formattedMoney(money),
        spokenText = spokenMoney(money),
        modifier = modifier,
        style = style,
        tone = tone,
        change = change?.let { formattedMoney(it) },
    )
}

private const val DEFAULT_MINOR_UNITS = 2
