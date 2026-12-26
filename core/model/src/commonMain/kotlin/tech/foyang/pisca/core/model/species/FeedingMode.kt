package tech.foyang.pisca.core.model.species

/** Le mode d'alimentation d'un bac (`meals.feedingModes`, CA-20b.1). */
public enum class FeedingMode(
    public val packId: String,
) {
    /** « À satiété » : la quantité réellement donnée est enregistrée, la ration calculée est une référence. */
    Satiety("satiety"),

    /** « Ration calculée » : la ration est la consigne. */
    Calculated("calculated"),
    ;

    public companion object {
        public fun of(packId: String): FeedingMode? = entries.firstOrNull { it.packId == packId }
    }
}
