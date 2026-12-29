package tech.foyang.pisca.core.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Ce qui est écrit dans un champ. L'écran fait foi pendant la frappe : la valeur revient de l'état de l'app avec un
 * temps de retard, et la remettre dans le champ effacerait les lettres tapées entre-temps.
 *
 * Une valeur qui revient est donc reconnue parmi celles que le champ a envoyées, et ignorée. Une valeur qu'il n'a pas
 * envoyée vient d'ailleurs (un curseur, une relecture, un autre bac) : elle le remplace.
 */
@Stable
public class Typing<T> internal constructor(
    text: String,
    private var received: T,
    private val write: (T) -> String,
) {
    public var text: String by mutableStateOf(text)
        private set

    /** Envoyées, pas encore revenues ; les plus anciennes d'abord. L'app peut en sauter, jamais les rendre dans le désordre. */
    private val sent = ArrayDeque<T>()

    /** La frappe a donné [text], qui vaut [value] pour l'app. */
    public fun type(
        text: String,
        value: T,
    ) {
        this.text = text
        if (value != (sent.lastOrNull() ?: received)) sent.addLast(value)
    }

    internal fun receive(value: T) {
        if (value == received) return
        received = value
        when (val at = sent.indexOf(value)) {
            -1 -> {
                sent.clear()
                text = write(value)
            }

            else -> {
                if (value == sent.last()) sent.clear() else repeat(at + 1) { sent.removeFirst() }
            }
        }
    }
}

/**
 * La saisie d'un champ dont l'app garde la valeur [value], lue comme un texte par [read] et écrite par [write]. Elle
 * survit à une recréation si elle dit encore la même chose que l'app.
 */
@Composable
public fun <T> rememberTyping(
    value: T,
    read: (String) -> T,
    write: (T) -> String,
): Typing<T> {
    val saver =
        Saver<Typing<T>, String>(
            save = { it.text },
            restore = { text -> Typing(if (read(text) == value) text else write(value), value, write) },
        )
    val typing = rememberSaveable(saver = saver) { Typing(write(value), value, write) }
    typing.receive(value)
    return typing
}

/** La même, pour un champ de texte libre. */
@Composable
public fun rememberTyping(value: String): Typing<String> = rememberTyping(value, read = { it }, write = { it })
