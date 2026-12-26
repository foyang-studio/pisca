package tech.foyang.pisca.core.model.species

/** La méthode d'alimentation d'un bac, au choix de l'éleveur (`meals.feedingModes`, CA-29.1). */
public enum class FeedingMode(
    public val packId: String,
) {
    /** « À satiété » : la quantité réellement donnée est enregistrée, la ration calculée est une référence. */
    Satiety("satiety"),

    /** « Ration calculée » : la ration est la consigne. */
    Calculated("calculated"),

    /** « Mon pourcentage » : un % du poids total du bac par jour, choisi par l'éleveur. */
    OwnPercent("own_percent"),

    /** « Mes quantités » : une quantité fixe par repas, choisie par l'éleveur. */
    OwnQuantities("own_quantities"),
    ;

    public companion object {
        public fun of(packId: String): FeedingMode? = entries.firstOrNull { it.packId == packId }
    }
}
