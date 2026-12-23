package tech.foyang.pisca.core.model

/**
 * Le mode d'alimentation d'un bac (CA-20b.1). Il se choisit à l'accueil et se change dans les
 * paramètres du bac ; le défaut vient du pack espèce (`meals.defaultMode`). Le code est la valeur
 * enregistrée, la même que dans `meals.feedingModes`.
 */
public enum class FeedingMode(
    public val code: String,
) {
    /** « À satiété » : le plan suit les horaires de l'éleveuse, la ration calculée sert de référence. */
    Satiety("satiety"),

    /** « Ration calculée » : la ration du pack est la consigne (US-20). */
    Calculated("calculated"),
    ;

    public companion object {
        public fun of(code: String): FeedingMode = entries.first { it.code == code }
    }
}
