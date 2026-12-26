package tech.foyang.pisca.core.model.pack

/** Les cinq statuts d'une valeur de pack (ADR-007 §2), avec leur nom dans le fichier. */
public enum class PackStatus(
    public val key: String,
) {
    Sourced("SOURCED"),
    Calculated("CALCULATED"),
    Hypothesis("HYPOTHESIS"),
    ToConfirm("TO_CONFIRM"),
    Invariant("INVARIANT"),
    ;

    public companion object {
        public fun of(key: String): PackStatus? = entries.firstOrNull { it.key == key }
    }
}
