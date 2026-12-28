package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import tech.foyang.pisca.core.ui.input.rememberTyping

/**
 * Un champ d'entier positif : chiffres seuls. Un champ vide vaut 0 pour le reste de l'app, mais l'écran garde ce qui est
 * écrit : « 0 » reste « 0 », et un champ jamais rempli n'est pas traité comme une faute.
 *
 * Les bornes ne sont pas jugées ici, mais par les règles du domaine (TankRules, FarmDraftRules).
 *
 * @param error le message de la règle, pour une valeur écrite mais refusée ; `null` s'il n'y a rien à corriger.
 * @param whenEmpty ce qu'il faut écrire, montré à la place de [error] si le champ est vide.
 */
@Composable
internal fun NumberField(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    error: String?,
    whenEmpty: String,
    modifier: Modifier = Modifier,
) {
    val typing = rememberTyping(value, read = String::number, write = ::written)
    val text = typing.text
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            val typed = input.filter(Char::isDigit).take(MAX_DIGITS)
            typing.type(typed, typed.number())
            onValueChange(typed.number())
        },
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(if (text.isEmpty()) whenEmpty else it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}

private fun written(value: Int): String = if (value == 0) "" else value.toString()

private fun String.number(): Int = toIntOrNull() ?: 0

/** Sept chiffres suffisent (10 km en centimètres, 1 000 m³ en litres) et ne débordent jamais un Int. */
private const val MAX_DIGITS = 7
