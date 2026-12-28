package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.foyang.pisca.core.ui.input.rememberTyping

/** Un nom à écrire, d'une ferme ou d'un bac. [note] se lit dessous : une aide, ou l'erreur si [isError]. */
@Composable
internal fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    note: String?,
    isError: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val typing = rememberTyping(value)
    OutlinedTextField(
        value = typing.text,
        onValueChange = {
            typing.type(it, it)
            onValueChange(it)
        },
        enabled = enabled,
        label = { Text(label) },
        isError = isError,
        supportingText = note?.let { { Text(it) } },
        singleLine = true,
        modifier = modifier,
    )
}
