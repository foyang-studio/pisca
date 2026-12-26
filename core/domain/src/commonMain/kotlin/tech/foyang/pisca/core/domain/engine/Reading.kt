package tech.foyang.pisca.core.domain.engine

/** Un résultat connu, ou « inconnu » avec ce qui manque. Inconnu n'est jamais zéro (CA-10.6). */
public sealed interface Reading<out T> {
    public data class Known<out T>(
        val value: T,
    ) : Reading<T>

    public data class Unknown(
        val missing: Set<Missing>,
    ) : Reading<Nothing> {
        init {
            require(missing.isNotEmpty()) { "un résultat inconnu dit ce qui manque" }
        }
    }

    public companion object {
        public fun unknown(vararg missing: Missing): Unknown = Unknown(missing.toSet())
    }
}

/** La valeur si elle est connue ; sinon `null`, pour un appelant qui n'a rien à en dire. */
public val <T : Any> Reading<T>.valueOrNull: T? get() = (this as? Reading.Known)?.value

/** Un calcul qui dépend d'un résultat inconnu est inconnu, pour la même raison (CA-10.6). */
public fun <T, R> Reading<T>.map(transform: (T) -> R): Reading<R> =
    when (this) {
        is Reading.Known -> Reading.Known(transform(value))
        is Reading.Unknown -> this
    }
