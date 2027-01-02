package tech.foyang.pisca.core.ui.input

import androidx.compose.ui.text.input.KeyboardType

/** Des grammes, écrits en kilos. */
public object KilogramEntry : EntryFormat {
    override val keyboard: KeyboardType = KeyboardType.Decimal

    /** Des chiffres et une seule virgule ; le point du clavier anglais en est une. Au-delà du gramme, rien ne s'écrit. */
    override fun clean(input: String): String {
        val text = input.replace('.', COMMA).filter { it.isDigit() || it == COMMA }
        val whole = text.substringBefore(COMMA).take(MAX_KILOGRAM_DIGITS)
        if (COMMA !in text) return whole
        return whole + COMMA + text.substringAfter(COMMA).filter(Char::isDigit).take(GRAM_DIGITS)
    }

    override fun read(text: String): Long? {
        if (text.none(Char::isDigit)) return null
        val grams = text.substringAfter(COMMA, "").padEnd(GRAM_DIGITS, '0')
        return (text.substringBefore(COMMA) + grams).toLong()
    }

    override fun write(value: Long?): String {
        if (value == null) return ""
        val digits = value.toString().padStart(GRAM_DIGITS + 1, '0')
        return (digits.dropLast(GRAM_DIGITS) + COMMA + digits.takeLast(GRAM_DIGITS)).trimEnd('0').trimEnd(COMMA)
    }

    private const val COMMA = ','
    private const val GRAM_DIGITS = 3
}

/** Mille tonnes, en kilos. */
private const val MAX_KILOGRAM_DIGITS = 6
