package tech.foyang.pisca.core.ui.input

import androidx.compose.ui.text.input.KeyboardType

/** Un pourcentage gardé en centièmes : « 2,5 » vaut 250. */
public object PercentEntry : EntryFormat {
    override val keyboard: KeyboardType = KeyboardType.Decimal

    override fun clean(input: String): String {
        val text = input.replace('.', COMMA).filter { it.isDigit() || it == COMMA }
        val whole = text.substringBefore(COMMA).take(WHOLE_DIGITS)
        if (COMMA !in text) return whole
        return whole + COMMA + text.substringAfter(COMMA).filter(Char::isDigit).take(DECIMALS)
    }

    override fun read(text: String): Long? {
        if (text.none(Char::isDigit)) return null
        return (text.substringBefore(COMMA) + text.substringAfter(COMMA, "").padEnd(DECIMALS, '0')).toLong()
    }

    override fun write(value: Long?): String {
        if (value == null) return ""
        val digits = value.toString().padStart(DECIMALS + 1, '0')
        return (digits.dropLast(DECIMALS) + COMMA + digits.takeLast(DECIMALS)).trimEnd('0').trimEnd(COMMA)
    }

    private const val COMMA = ','
    private const val DECIMALS = 2
}

/** Cent, au plus. */
private const val WHOLE_DIGITS = 3
