package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import tech.foyang.pisca.core.ui.input.rememberTyping

/** Un entier facultatif : un champ vide vaut `null`, jamais zéro. [hint] l'accompagne, [error] le remplace. */
@Composable
internal fun AmountField(
    value: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    hint: String? = null,
    error: String? = null,
) = EntryField(value, onValueChange, label, WholeEntry, modifier, unit, hint, error)

/** Un poids écrit en kilos (« 25,5 »), gardé en grammes. */
@Composable
internal fun KilogramField(
    grams: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    hint: String? = null,
    error: String? = null,
) = EntryField(grams, onValueChange, label, KilogramEntry, modifier, unit, hint, error)

@Composable
private fun EntryField(
    value: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    format: EntryFormat,
    modifier: Modifier,
    unit: String?,
    hint: String?,
    error: String?,
) {
    val typing = rememberTyping(value, read = format::read, write = format::write)
    OutlinedTextField(
        value = typing.text,
        onValueChange = { input ->
            val typed = format.clean(input)
            typing.type(typed, format.read(typed))
            onValueChange(format.read(typed))
        },
        label = { Text(label) },
        suffix = unit?.let { { Text(it) } },
        isError = error != null,
        supportingText = (error ?: hint)?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = format.keyboard, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}

/** Comment une valeur s'écrit dans un champ. */
internal interface EntryFormat {
    val keyboard: KeyboardType

    /** Ce que le champ garde de la frappe. */
    fun clean(input: String): String

    fun read(text: String): Long?

    fun write(value: Long?): String
}

internal object WholeEntry : EntryFormat {
    override val keyboard = KeyboardType.Number

    override fun clean(input: String): String = input.filter(Char::isDigit).take(MAX_DIGITS)

    override fun read(text: String): Long? = text.toLongOrNull()

    override fun write(value: Long?): String = value?.toString().orEmpty()
}

internal object KilogramEntry : EntryFormat {
    override val keyboard = KeyboardType.Decimal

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

/** Neuf chiffres : un milliard d'unités, et le produit de deux champs tient encore dans un `Long`. */
private const val MAX_DIGITS = 9

/** Mille tonnes, en kilos. */
private const val MAX_KILOGRAM_DIGITS = 6
