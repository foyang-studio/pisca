package tech.foyang.pisca.core.model

/** Clair, sombre, ou comme le système. Le code est la valeur enregistrée. */
public enum class ThemeMode(
    public val code: String,
) {
    System("system"),
    Light("light"),
    Dark("dark"),
    ;

    public companion object {
        /** Une valeur inconnue (enregistrée par une version future) se lit [System]. */
        public fun of(code: String?): ThemeMode = entries.firstOrNull { it.code == code } ?: System
    }
}
