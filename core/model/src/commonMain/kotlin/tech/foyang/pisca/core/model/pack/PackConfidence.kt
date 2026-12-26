package tech.foyang.pisca.core.model.pack

/** La confiance d'une HYPOTHÈSE (README des packs), avec son nom dans le fichier. */
public enum class PackConfidence(
    public val key: String,
) {
    High("high"),
    Medium("medium"),
    Low("low"),
    ;

    public companion object {
        public fun of(key: String): PackConfidence? = entries.firstOrNull { it.key == key }
    }
}
