package tech.foyang.pisca.core.ui.input

import androidx.compose.ui.text.input.KeyboardType

/** Des demi-unités, écrites en unités : « 11,5 » vaut 23. Entre deux demies, rien ne se garde. */
public object HalfUnitEntry : EntryFormat {
    override val keyboard: KeyboardType = KeyboardType.Decimal

    override fun clean(input: String): String {
        val text = input.replace('.', COMMA).filter { it.isDigit() || it == COMMA }
        val whole = text.substringBefore(COMMA).take(MAX_UNIT_DIGITS)
        if (COMMA !in text) return whole
        return whole + COMMA + text.substringAfter(COMMA).filter { it == HALF || it == NONE }.take(1)
    }

    override fun read(text: String): Long? {
        if (text.none(Char::isDigit)) return null
        val whole = text.substringBefore(COMMA).ifEmpty { "0" }.toLong()
        return whole * 2 + if (text.substringAfter(COMMA, "") == HALF.toString()) 1 else 0
    }

    override fun write(value: Long?): String = value?.let { "${it / 2}" + if (it % 2 == 0L) "" else "$COMMA$HALF" }.orEmpty()

    private const val COMMA = ','
    private const val HALF = '5'
    private const val NONE = '0'
}

/** Quatre chiffres : aucun repas ne se mesure en dizaines de milliers de boîtes. */
private const val MAX_UNIT_DIGITS = 4
