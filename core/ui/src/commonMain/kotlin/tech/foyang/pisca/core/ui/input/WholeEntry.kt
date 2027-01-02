package tech.foyang.pisca.core.ui.input

import androidx.compose.ui.text.input.KeyboardType

/** Un entier, sans séparateur. */
public object WholeEntry : EntryFormat {
    override val keyboard: KeyboardType = KeyboardType.Number

    override fun clean(input: String): String = input.filter(Char::isDigit).take(MAX_DIGITS)

    override fun read(text: String): Long? = text.toLongOrNull()

    override fun write(value: Long?): String = value?.toString().orEmpty()
}

/** Neuf chiffres : un milliard d'unités, et le produit de deux champs tient encore dans un `Long`. */
private const val MAX_DIGITS = 9
