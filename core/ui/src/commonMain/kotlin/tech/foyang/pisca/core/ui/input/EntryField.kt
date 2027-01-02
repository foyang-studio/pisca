package tech.foyang.pisca.core.ui.input

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction

/** Un entier facultatif : un champ vide vaut `null`, jamais zéro. [hint] l'accompagne, [error] le remplace. */
@Composable
public fun AmountField(
    value: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    hint: String? = null,
    error: String? = null,
) {
    EntryField(value, onValueChange, label, WholeEntry, modifier, unit, hint, error)
}

/** Un poids écrit en kilos (« 25,5 »), gardé en grammes. */
@Composable
public fun KilogramField(
    grams: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    hint: String? = null,
    error: String? = null,
) {
    EntryField(grams, onValueChange, label, KilogramEntry, modifier, unit, hint, error)
}

/** Un nombre écrit et relu par [format]. */
@Composable
public fun EntryField(
    value: Long?,
    onValueChange: (Long?) -> Unit,
    label: String,
    format: EntryFormat,
    modifier: Modifier = Modifier,
    unit: String? = null,
    hint: String? = null,
    error: String? = null,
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
