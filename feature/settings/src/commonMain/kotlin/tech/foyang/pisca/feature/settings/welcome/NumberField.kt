package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

/**
 * Un champ d'entier positif : chiffres seuls, vide pour 0. Les bornes ne sont pas jugées ici, mais par
 * les règles du domaine (TankRules, FarmRules) : [error] est leur message, montré sous le champ.
 */
@Composable
internal fun NumberField(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = if (value == 0) "" else value.toString(),
        onValueChange = { typed -> onValueChange(typed.filter(Char::isDigit).take(MAX_DIGITS).toIntOrNull() ?: 0) },
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

/** Sept chiffres suffisent (10 km en centimètres, 1 000 m³ en litres) et ne débordent jamais un Int. */
private const val MAX_DIGITS = 7
