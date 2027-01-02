package tech.foyang.pisca.core.ui.input

import androidx.compose.ui.text.input.KeyboardType

/** Comment une valeur s'écrit dans un champ. */
public interface EntryFormat {
    public val keyboard: KeyboardType

    /** Ce que le champ garde de la frappe. */
    public fun clean(input: String): String

    public fun read(text: String): Long?

    public fun write(value: Long?): String
}
