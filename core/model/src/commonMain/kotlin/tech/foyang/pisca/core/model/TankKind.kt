package tech.foyang.pisca.core.model

/** Le type de bac (CA-02.3). Le code est la valeur enregistrée. */
public enum class TankKind(
    public val code: String,
) {
    Tarp("tarp"),
    Concrete("concrete"),
    Plastic("plastic"),
    Pond("pond"),
    Cage("cage"),
    ;

    public companion object {
        public fun of(code: String): TankKind = entries.first { it.code == code }
    }
}
