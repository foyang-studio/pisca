package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/**
 * Un champ d'entier positif : chiffres seuls, vide pour 0. Les bornes ne sont pas jugées ici, mais par
 * les règles du domaine (TankRules, FarmRules), dont l'écran montre les messages.
 */
@Composable
internal fun NumberField(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = if (value == 0) "" else value.toString(),
        onValueChange = { typed -> onValueChange(typed.filter(Char::isDigit).take(MAX_DIGITS).toIntOrNull() ?: 0) },
        label = { Text(label) },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

/** Sept chiffres suffisent (10 km en centimètres, 1 000 m³ en litres) et ne débordent jamais un Int. */
private const val MAX_DIGITS = 7
